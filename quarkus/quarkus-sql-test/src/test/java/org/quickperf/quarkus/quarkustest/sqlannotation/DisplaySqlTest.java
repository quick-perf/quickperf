/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.sqlannotation;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.quickperf.SqlFormatterOfTheTests;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.DisplaySql;
import org.quickperf.sql.annotation.DisplaySqlOfTestMethodBody;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

// @DisplaySql and @DisplaySqlOfTestMethodBody print the SQL statements on the standard output. This test captures the
// standard output while the scenario runs: QuarkusScenarios runs a scenario class only once, so no other test may run
// DisplayingTheSql.
@DisableQuickPerf
public class DisplaySqlTest {

    private static final String SQL_OF_THE_BEFORE_EACH_METHOD = "select 'sql-of-the-before-each-method'";

    private static final String BEGINNING_OF_THE_TEST = "### Beginning of the test ";

    private static final String END_OF_THE_TEST = "### End of the test ";

    // The name of a test method is the beginning of the name of the other one
    private static final String END_OF_THE_TEST_NAME = "()";

    // PlayerService selects the players, then their teams
    @QuarkusTest
    public static class DisplayingTheSql {

        @Inject
        PlayerService playerService;

        @Inject
        AgroalDataSource dataSource;

        // Marks the beginning of the output of the test, before the SQL statements of the @BeforeEach method
        @BeforeEach
        public void before_each(TestInfo testInfo) throws SQLException {
            System.out.println(BEGINNING_OF_THE_TEST + testInfo.getTestMethod().get().getName() + END_OF_THE_TEST_NAME);
            try (Connection connection = dataSource.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery(SQL_OF_THE_BEFORE_EACH_METHOD)) {
                assertThat(resultSet.next()).isTrue();
            }
        }

        @AfterEach
        public void after_each(TestInfo testInfo) {
            System.out.println(END_OF_THE_TEST + testInfo.getTestMethod().get().getName() + END_OF_THE_TEST_NAME);
        }

        @DisplaySql
        @Test
        public void display_the_sql_statements_of_the_test() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @DisplaySqlOfTestMethodBody
        @Test
        public void display_the_sql_statements_of_the_test_method_body() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    private static ScenarioResult result;

    private static String standardOutput;

    private static synchronized void runTheScenarioCapturingTheStandardOutput() {
        if (result != null) {
            return;
        }
        PrintStream initialStandardOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output, true, "UTF-8"));
            result = QuarkusScenarios.run(DisplayingTheSql.class);
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        } finally {
            System.setOut(initialStandardOutput);
        }
        try {
            standardOutput = output.toString("UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String standardOutputOf(String testMethodName) {
        runTheScenarioCapturingTheStandardOutput();
        String beginning = BEGINNING_OF_THE_TEST + testMethodName + END_OF_THE_TEST_NAME;
        String end = END_OF_THE_TEST + testMethodName + END_OF_THE_TEST_NAME;
        int beginningIndex = standardOutput.indexOf(beginning);
        int endIndex = standardOutput.indexOf(end);
        assertThat(beginningIndex).as("Beginning of the output of " + testMethodName + " in:%n%s", standardOutput)
                                  .isNotNegative();
        assertThat(endIndex).as("End of the output of " + testMethodName + " in:%n%s", standardOutput)
                            .isGreaterThan(beginningIndex);
        return standardOutput.substring(beginningIndex + beginning.length(), endIndex);
    }

    @Test
    public void should_pass_the_tests_displaying_the_sql_statements() {
        runTheScenarioCapturingTheStandardOutput();
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isZero();
    }

    @Test
    public void should_display_the_sql_statements_of_the_test_method_and_of_the_before_each_method_with_display_sql() {
        String output = standardOutputOf("display_the_sql_statements_of_the_test");
        assertThat(output).contains(SQL_OF_THE_BEFORE_EACH_METHOD)
                          .contains("from player")
                          .contains("from team")
                          .contains(SqlFormatterOfTheTests.MARK);
    }

    @Test
    public void should_display_only_the_sql_statements_of_the_test_method_body_with_display_sql_of_test_method_body() {
        String output = standardOutputOf("display_the_sql_statements_of_the_test_method_body");
        assertThat(output).contains("from player")
                          .contains("from team")
                          .contains(SqlFormatterOfTheTests.MARK)
                          .contains("Use @DisplaySql to also see queries before and after test execution.")
                          .doesNotContain(SQL_OF_THE_BEFORE_EACH_METHOD);
    }

}
