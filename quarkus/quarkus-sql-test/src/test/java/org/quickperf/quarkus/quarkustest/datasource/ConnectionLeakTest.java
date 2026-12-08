/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.datasource;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@DisableQuickPerf
public class ConnectionLeakTest {

    @QuarkusTest
    public static class ConnectionLeak {

        @Inject
        AgroalDataSource dataSource;

        private Connection leakedConnection;

        // Gives the leaked connection back to the pool, after QuickPerf has checked the test method
        @AfterEach
        public void closeTheLeakedConnection() throws SQLException {
            if (leakedConnection != null) {
                leakedConnection.close();
            }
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

    }

    @Test
    public void should_detect_a_connection_not_given_back_to_the_pool() {
        ScenarioResult result = QuarkusScenarios.run(ConnectionLeak.class);
        assertThat(result.getFailureOf("leak_a_connection")).contains("[PERF] Database connection leak");
    }

    @Test
    public void should_not_report_a_leak_when_the_connection_is_closed() {
        ScenarioResult result = QuarkusScenarios.run(ConnectionLeak.class);
        assertThat(result.isSuccessful("close_the_connection")).as(result.toString()).isTrue();
    }

}
