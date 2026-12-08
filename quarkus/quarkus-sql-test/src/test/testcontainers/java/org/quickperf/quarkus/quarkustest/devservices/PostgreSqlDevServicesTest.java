/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.devservices;

import io.agroal.api.AgroalDataSource;
import io.quarkus.agroal.DataSource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.sql.connection.QuickPerfDatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.quarkus.quarkustest.devservices.PostgreSqlDevServicesProfile.DATA_SOURCE_NAME;

// A PostgreSQL database started by Quarkus Dev Services, used with JDBC: the data source is created from the
// configuration that Dev Services give at startup, and the JDBC driver is the one of PostgreSQL
@DisableQuickPerf
public class PostgreSqlDevServicesTest {

    // The start of the assertion error of a test that breaks one QuickPerf annotation and throws no exception
    static final String PERF_ISSUE_ONLY = "a performance-related property is not respected";

    // In the assertion error of a test that breaks a QuickPerf annotation and throws an exception
    static final String FUNCTIONAL_ISSUE = "FUNCTIONAL PROPERTY";

    @QuarkusTest
    @TestProfile(PostgreSqlDevServicesProfile.class)
    public static class PostgreSqlWithJdbc {

        private static final String SELECT = "select current_database()";

        // Not an injected @DataSource(DATA_SOURCE_NAME): Quarkus adds the test classes to each application it builds
        // for the tests, and the data source only exists in the application of the test profile
        @Inject
        @Any
        Instance<AgroalDataSource> dataSources;

        private AgroalDataSource dataSource;

        private Connection leakedConnection;

        @BeforeEach
        public void lookUpTheDataSource() {
            dataSource = dataSources.select(new DataSource.DataSourceLiteral(DATA_SOURCE_NAME)).get();
        }

        // Gives the leaked connection back to the pool, after QuickPerf has checked the test method
        @AfterEach
        public void closeTheLeakedConnection() throws SQLException {
            if (leakedConnection != null) {
                leakedConnection.close();
            }
        }

        @Test
        public void the_data_source_of_dev_services_hands_out_quickperf_connections() throws SQLException {
            try (Connection connection = dataSource.getConnection()) {
                assertThat(connection).isInstanceOf(QuickPerfDatabaseConnection.class);
                assertThat(connection.getMetaData().getDatabaseProductName()).isEqualTo("PostgreSQL");
            }
        }

        @ExpectSelect(1)
        @Test
        public void select_expecting_one_select() throws SQLException {
            select();
        }

        @ExpectSelect(2)
        @Test
        public void select_expecting_two_selects() throws SQLException {
            select();
        }

        @ExpectNoConnectionLeak
        @Test
        public void close_the_connection() throws SQLException {
            dataSource.getConnection().close();
        }

        @ExpectNoConnectionLeak
        @Test
        public void leak_a_connection() throws SQLException {
            leakedConnection = dataSource.getConnection();
        }

        private void select() throws SQLException {
            try (Connection connection = dataSource.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery(SELECT)) {
                assertThat(resultSet.next()).isTrue();
            }
        }

    }

    @Test
    public void should_hand_out_quickperf_connections_to_the_database_started_by_dev_services() {
        ScenarioResult result = QuarkusScenarios.run(PostgreSqlWithJdbc.class);
        assertThat(result.isSuccessful("the_data_source_of_dev_services_hands_out_quickperf_connections"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_count_the_selects_sent_to_postgresql() {
        ScenarioResult result = QuarkusScenarios.run(PostgreSqlWithJdbc.class);
        assertThat(result.isSuccessful("select_expecting_one_select")).as(result.toString()).isTrue();
        assertThat(result.getFailureOf("select_expecting_two_selects"))
                .contains("AssertionError: " + PERF_ISSUE_ONLY)
                .doesNotContain(FUNCTIONAL_ISSUE)
                .contains("[PERF] You may think that <2> select statements were sent to the database")
                .contains("But there is in fact <1>...")
                .contains(PostgreSqlWithJdbc.SELECT);
    }

    @Test
    public void should_detect_a_connection_leak_with_postgresql() {
        ScenarioResult result = QuarkusScenarios.run(PostgreSqlWithJdbc.class);
        assertThat(result.isSuccessful("close_the_connection")).as(result.toString()).isTrue();
        assertThat(result.getFailureOf("leak_a_connection"))
                .contains("AssertionError: " + PERF_ISSUE_ONLY)
                .doesNotContain(FUNCTIONAL_ISSUE)
                .contains("[PERF] Database connection leak");
    }

    @Test
    public void should_fail_only_the_tests_breaking_their_annotation() {
        ScenarioResult result = QuarkusScenarios.run(PostgreSqlWithJdbc.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(5);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
    }

}
