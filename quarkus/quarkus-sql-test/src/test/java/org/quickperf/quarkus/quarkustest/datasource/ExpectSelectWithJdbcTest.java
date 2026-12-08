/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.datasource;

import io.agroal.api.AgroalDataSource;
import io.quarkus.agroal.DataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

@DisableQuickPerf
public class ExpectSelectWithJdbcTest {

    @QuarkusTest
    public static class SelectWithJdbc {

        @Inject
        AgroalDataSource dataSource;

        @Inject
        @DataSource("other")
        AgroalDataSource namedDataSource;

        @ExpectSelect(1)
        @Test
        public void select_with_the_default_data_source_expecting_one_select() throws SQLException {
            selectWith(dataSource.getConnection());
        }

        @ExpectSelect(2)
        @Test
        public void select_with_the_default_data_source_expecting_two_selects() throws SQLException {
            selectWith(dataSource.getConnection());
        }

        @ExpectSelect(1)
        @Test
        public void select_with_a_named_data_source_expecting_one_select() throws SQLException {
            selectWith(namedDataSource.getConnection());
        }

        @ExpectSelect(2)
        @Test
        public void select_with_a_named_data_source_expecting_two_selects() throws SQLException {
            selectWith(namedDataSource.getConnection());
        }

        @ExpectSelect(1)
        @Test
        public void select_with_a_read_only_connection_expecting_one_select() throws Exception {
            selectWith(aReadOnlyConnection());
        }

        @ExpectSelect(2)
        @Test
        public void select_with_a_read_only_connection_expecting_two_selects() throws Exception {
            selectWith(aReadOnlyConnection());
        }

        // AgroalDataSource has getReadOnlyConnection() since Agroal 3.0 (Quarkus 3.33): called by reflection, so that
        // this class compiles with every Quarkus version. Before, the select uses getConnection()
        private Connection aReadOnlyConnection() throws Exception {
            Method getReadOnlyConnection;
            try {
                getReadOnlyConnection = AgroalDataSource.class.getMethod("getReadOnlyConnection");
            } catch (NoSuchMethodException noReadOnlyConnectionBeforeAgroal3) {
                return dataSource.getConnection();
            }
            return (Connection) getReadOnlyConnection.invoke(dataSource);
        }

        private static void selectWith(Connection connection) throws SQLException {
            try (Connection closedAtTheEnd = connection;
                 Statement statement = closedAtTheEnd.createStatement();
                 ResultSet resultSet = statement.executeQuery("select 1")) {
                assertThat(resultSet.next()).isTrue();
            }
        }

    }

    @Test
    public void should_count_the_selects_of_the_default_data_source() {
        ScenarioResult result = QuarkusScenarios.run(SelectWithJdbc.class);
        assertThat(result.isSuccessful("select_with_the_default_data_source_expecting_one_select"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("select_with_the_default_data_source_expecting_two_selects"))
                .contains("[PERF] You may think that <2> select statements were sent to the database");
    }

    @Test
    public void should_count_the_selects_of_a_named_data_source() {
        ScenarioResult result = QuarkusScenarios.run(SelectWithJdbc.class);
        assertThat(result.isSuccessful("select_with_a_named_data_source_expecting_one_select"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("select_with_a_named_data_source_expecting_two_selects"))
                .contains("[PERF] You may think that <2> select statements were sent to the database");
    }

    @Test
    public void should_count_the_selects_of_a_read_only_connection() {
        ScenarioResult result = QuarkusScenarios.run(SelectWithJdbc.class);
        assertThat(result.isSuccessful("select_with_a_read_only_connection_expecting_one_select"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("select_with_a_read_only_connection_expecting_two_selects"))
                .contains("[PERF] You may think that <2> select statements were sent to the database");
    }

    @Test
    public void should_fail_only_the_tests_expecting_a_wrong_number_of_selects() {
        ScenarioResult result = QuarkusScenarios.run(SelectWithJdbc.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(6);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(3);
    }

}
