/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.agroal.api.AgroalDataSource;
import io.quarkus.agroal.DataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectJdbcQueryExecution;
import org.quickperf.sql.annotation.ExpectSelect;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

// application.properties makes Flyway migrate the named data source "other" at each start of the application, through
// QuickPerf connections of the data source. Flyway creates its schema history table and applies the migration
// (V1__create_the_migrated_city_table.sql), or only reads the schema history table when the in-memory database
// outlives a previous start in the same JVM. None of these SQL statements is counted in a test. Every scenario of this
// module starts the application with Flyway: their expected results also show that Flyway changes none of them.
@DisableQuickPerf
public class FlywayAtStartupTest {

    @QuarkusTest
    public static class ExpectSelectAfterAFlywayMigrationAtStartup {

        @Inject
        @DataSource("other")
        AgroalDataSource otherDataSource;

        @ExpectSelect(1)
        @Test
        public void select_the_rows_of_the_migrated_table_expecting_one_select() throws SQLException {
            assertThat(countTheMigratedCities()).isEqualTo(2);
        }

        @ExpectJdbcQueryExecution(1)
        @Test
        public void select_the_rows_of_the_migrated_table_expecting_one_jdbc_execution() throws SQLException {
            assertThat(countTheMigratedCities()).isEqualTo(2);
        }

        @ExpectSelect(2)
        @Test
        public void select_the_rows_of_the_migrated_table_expecting_two_selects() throws SQLException {
            assertThat(countTheMigratedCities()).isEqualTo(2);
        }

        // Only the migration creates this table and inserts its rows
        private int countTheMigratedCities() throws SQLException {
            try (Connection connection = otherDataSource.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("select count(*) from migrated_city")) {
                assertThat(resultSet.next()).isTrue();
                return resultSet.getInt(1);
            }
        }

    }

    @Test
    public void should_not_count_the_sql_statements_executed_by_flyway_at_startup() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectAfterAFlywayMigrationAtStartup.class);
        assertThat(result.isSuccessful("select_the_rows_of_the_migrated_table_expecting_one_select"))
                .as(result.toString()).isTrue();
        assertThat(result.isSuccessful("select_the_rows_of_the_migrated_table_expecting_one_jdbc_execution"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_count_the_select_of_a_table_created_by_a_flyway_migration() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectAfterAFlywayMigrationAtStartup.class);
        assertThat(result.getFailureOf("select_the_rows_of_the_migrated_table_expecting_two_selects"))
                .contains("[PERF] You may think that <2> select statements were sent to the database")
                .contains("But there is in fact <1>...");
    }

    @Test
    public void should_fail_only_the_test_expecting_a_wrong_number_of_selects_after_a_flyway_migration() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectAfterAFlywayMigrationAtStartup.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
    }

}
