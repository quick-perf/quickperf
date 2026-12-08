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
import org.quickperf.sql.connection.QuickPerfDatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

// Fails if the extension does not install the QuickPerf proxy, whatever the QuickPerf annotations report: a change of
// Quarkus or Agroal is then reported as such, and not as a wrong number of SQL statements
@DisableQuickPerf
public class QuickPerfConnectionTest {

    @QuarkusTest
    public static class ConnectionsOfTheDataSources {

        @Inject
        AgroalDataSource dataSource;

        @Inject
        @DataSource("other")
        AgroalDataSource namedDataSource;

        @Test
        public void the_default_data_source_hands_out_quickperf_connections() throws SQLException {
            try (Connection connection = dataSource.getConnection()) {
                assertThat(connection).isInstanceOf(QuickPerfDatabaseConnection.class);
            }
        }

        @Test
        public void a_named_data_source_hands_out_quickperf_connections() throws SQLException {
            try (Connection connection = namedDataSource.getConnection()) {
                assertThat(connection).isInstanceOf(QuickPerfDatabaseConnection.class);
            }
        }

    }

    @Test
    public void should_hand_out_quickperf_connections() {
        ScenarioResult result = QuarkusScenarios.run(ConnectionsOfTheDataSources.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isZero();
    }

}
