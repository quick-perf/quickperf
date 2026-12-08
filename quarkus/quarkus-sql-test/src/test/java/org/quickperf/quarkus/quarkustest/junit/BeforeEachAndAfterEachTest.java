/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.DisplaySql;
import org.quickperf.sql.annotation.DisplaySqlOfTestMethodBody;
import org.quickperf.sql.annotation.ExpectSelect;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.quarkus.quarkustest.junit.JdbcStatements.executeSelect;

// QuickPerf checks the SQL statements of the test method body: the ones of the @BeforeEach and @AfterEach methods are
// not counted. @DisplaySql also displays the SQL statements executed before the test method, from the @BeforeEach
// methods, and after it with quick-perf-junit6, from the @AfterEach methods. @DisplaySqlOfTestMethodBody only displays
// the ones of the test method body
@DisableQuickPerf
public class BeforeEachAndAfterEachTest {

    private static final String SQL_OF_THE_BEFORE_EACH_METHOD = "'sql-of-the-before-each-method'";

    private static final String SQL_OF_THE_AFTER_EACH_METHOD = "'sql-of-the-after-each-method'";

    private static final String SQL_OF_THE_TEST_DISPLAYING_ITS_SQL = "'sql-of-the-test-displaying-its-sql'";

    private static final String SQL_OF_THE_TEST_DISPLAYING_THE_SQL_OF_ITS_BODY =
            "'sql-of-the-test-displaying-the-sql-of-its-body'";

    @QuarkusTest
    public static class SqlOfTheBeforeEachAndAfterEachMethods {

        @Inject
        AgroalDataSource dataSource;

        @BeforeEach
        public void before_each() throws SQLException {
            executeSelect(dataSource, "select " + SQL_OF_THE_BEFORE_EACH_METHOD);
        }

        @AfterEach
        public void after_each() throws SQLException {
            executeSelect(dataSource, "select " + SQL_OF_THE_AFTER_EACH_METHOD);
        }

        @ExpectSelect(1)
        @Test
        public void execute_one_select_in_the_test_method_expecting_one() throws SQLException {
            executeSelect(dataSource, "select 1");
        }

        @ExpectSelect(3)
        @Test
        public void execute_one_select_in_the_test_method_expecting_three() throws SQLException {
            executeSelect(dataSource, "select 1");
        }

        @DisplaySql
        @Test
        public void display_the_sql() throws SQLException {
            executeSelect(dataSource, "select " + SQL_OF_THE_TEST_DISPLAYING_ITS_SQL);
        }

        @DisplaySqlOfTestMethodBody
        @Test
        public void display_the_sql_of_the_test_method_body() throws SQLException {
            executeSelect(dataSource, "select " + SQL_OF_THE_TEST_DISPLAYING_THE_SQL_OF_ITS_BODY);
        }

    }

    private static ScenarioResult result;

    private static String standardOutput;

    // The SQL statements are displayed on the standard output: it is captured during the only execution of the scenario
    private static synchronized ScenarioResult runTheScenario() {
        if (result == null) {
            PrintStream standardOutputStream = System.out;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try {
                System.setOut(new PrintStream(new TeeOutputStream(standardOutputStream, output), true));
                result = QuarkusScenarios.run(SqlOfTheBeforeEachAndAfterEachMethods.class);
            } finally {
                System.setOut(standardOutputStream);
            }
            standardOutput = new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
        return result;
    }

    @Test
    public void should_not_count_the_selects_of_the_before_each_and_after_each_methods() {
        ScenarioResult result = runTheScenario();
        assertThat(result.isSuccessful("execute_one_select_in_the_test_method_expecting_one"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("execute_one_select_in_the_test_method_expecting_three"))
                .contains("[PERF] You may think that <3> select statements were sent to the database")
                .contains("But there is in fact <1>");
    }

    @Test
    public void should_display_the_sql_of_the_before_each_methods_with_display_sql() {
        ScenarioResult result = runTheScenario();
        assertThat(result.isSuccessful("display_the_sql")).as(result.toString()).isTrue();
        // Only displayed by the test annotated with @DisplaySql
        assertThat(occurrencesIn(standardOutput, SQL_OF_THE_BEFORE_EACH_METHOD)).as(standardOutput).isEqualTo(1);
        assertThat(occurrencesIn(standardOutput, SQL_OF_THE_TEST_DISPLAYING_ITS_SQL)).as(standardOutput).isEqualTo(1);
    }

    // quick-perf-junit6 releases the recorder of @DisplaySql after the @AfterEach methods, quick-perf-junit5 when the
    // test method ends
    @Test
    public void should_display_the_sql_of_the_after_each_methods_with_display_sql_and_quick_perf_junit6() {
        runTheScenario();
        int displaysOfTheSqlOfTheAfterEachMethod = occurrencesIn(standardOutput, SQL_OF_THE_AFTER_EACH_METHOD);
        if (isQuickPerfJUnit6()) {
            assertThat(displaysOfTheSqlOfTheAfterEachMethod).as(standardOutput).isEqualTo(1);
        } else {
            assertThat(displaysOfTheSqlOfTheAfterEachMethod).as(standardOutput).isZero();
        }
    }

    private static boolean isQuickPerfJUnit6() {
        try {
            Class.forName("org.quickperf.junit6.QuickPerfTestExtension");
            return true;
        } catch (ClassNotFoundException quickPerfJUnit5) {
            return false;
        }
    }

    @Test
    public void should_display_the_sql_of_the_test_method_body_only_with_display_sql_of_test_method_body() {
        ScenarioResult result = runTheScenario();
        assertThat(result.isSuccessful("display_the_sql_of_the_test_method_body")).as(result.toString()).isTrue();
        assertThat(occurrencesIn(standardOutput, SQL_OF_THE_TEST_DISPLAYING_THE_SQL_OF_ITS_BODY))
                .as(standardOutput).isEqualTo(1);
        assertThat(standardOutput).contains("Use @DisplaySql to also see queries before and after test execution.");
    }

    @Test
    public void should_fail_only_the_test_expecting_a_wrong_number_of_selects_in_its_body() {
        ScenarioResult result = runTheScenario();
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
    }

    private static int occurrencesIn(String text, String fragment) {
        int occurrences = 0;
        for (int index = text.indexOf(fragment); index >= 0; index = text.indexOf(fragment, index + 1)) {
            occurrences++;
        }
        return occurrences;
    }

    private static class TeeOutputStream extends OutputStream {

        private final OutputStream first;

        private final OutputStream second;

        private TeeOutputStream(OutputStream first, OutputStream second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public void write(int b) {
            write(new byte[] {(byte) b}, 0, 1);
        }

        @Override
        public synchronized void write(byte[] bytes, int offset, int length) {
            writeTo(first, bytes, offset, length);
            writeTo(second, bytes, offset, length);
        }

        private static void writeTo(OutputStream outputStream, byte[] bytes, int offset, int length) {
            try {
                outputStream.write(bytes, offset, length);
                outputStream.flush();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

    }

}
