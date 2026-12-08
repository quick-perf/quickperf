/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.sql.connection.QuickPerfDatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

// An Agroal pool created by the application with AgroalDataSource.from(...), and not by Quarkus: its connections also
// come from the Agroal pool class that the extension transforms, so they are QuickPerf connections too
@DisableQuickPerf
public class PoolOfTheApplicationTest {

    @QuarkusTest
    public static class ExpectSelectWithAPoolOfTheApplication {

        @Inject
        PoolOfTheApplication poolOfTheApplication;

        // AgroalDataSource.from(...) creates an io.agroal.pool.DataSource, through the AgroalDataSourceProvider of
        // agroal-pool: the class that the extension transforms. Without the extension, the pool would hand out the
        // connection wrappers of Agroal
        @Test
        public void the_pool_of_the_application_hands_out_quickperf_connections() throws SQLException {
            AgroalDataSource pool = poolOfTheApplication.getPool();
            assertThat(pool.getClass().getName()).isEqualTo("io.agroal.pool.DataSource");
            try (Connection connection = pool.getConnection()) {
                assertThat(connection).isInstanceOf(QuickPerfDatabaseConnection.class);
            }
        }

        @ExpectSelect(1)
        @Test
        public void select_with_the_pool_of_the_application_expecting_one_select() throws SQLException {
            assertThat(countTheStadiums()).isEqualTo(2);
        }

        @ExpectSelect(2)
        @Test
        public void select_with_the_pool_of_the_application_expecting_two_selects() throws SQLException {
            assertThat(countTheStadiums()).isEqualTo(2);
        }

        private int countTheStadiums() throws SQLException {
            try (Connection connection = poolOfTheApplication.getPool().getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("select count(*) from stadium")) {
                assertThat(resultSet.next()).isTrue();
                return resultSet.getInt(1);
            }
        }

    }

    @Test
    public void should_hand_out_quickperf_connections_from_a_pool_created_by_the_application() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithAPoolOfTheApplication.class);
        assertThat(result.isSuccessful("the_pool_of_the_application_hands_out_quickperf_connections"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_count_the_selects_of_a_pool_created_by_the_application() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithAPoolOfTheApplication.class);
        assertThat(result.isSuccessful("select_with_the_pool_of_the_application_expecting_one_select"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("select_with_the_pool_of_the_application_expecting_two_selects"))
                .contains("[PERF] You may think that <2> select statements were sent to the database")
                .contains("But there is in fact <1>...");
    }

    @Test
    public void should_fail_only_the_test_expecting_a_wrong_number_of_selects_from_the_pool_of_the_application() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithAPoolOfTheApplication.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
    }

}
