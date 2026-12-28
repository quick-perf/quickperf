/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.datasource;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectAllConnectionsUsed;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

@DisableQuickPerf
public class UnusedConnectionTest {

    @QuarkusTest
    @ExpectAllConnectionsUsed
    public static class UnusedConnection {

        @Inject
        AgroalDataSource dataSource;

        @Test
        public void use_the_connection() throws SQLException {
            try (Connection connection = dataSource.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute("select 1");
            }
        }

        @Test
        public void do_not_use_the_connection() throws SQLException {
            dataSource.getConnection().close();
        }

    }

    @Test
    public void should_report_an_unused_connection() {
        ScenarioResult result = QuarkusScenarios.run(UnusedConnection.class);
        assertThat(result.getFailureOf("do_not_use_the_connection"))
                .contains("[PERF] Database connection obtained but not used");
    }

    @Test
    public void should_not_report_a_used_connection() {
        ScenarioResult result = QuarkusScenarios.run(UnusedConnection.class);
        assertThat(result.isSuccessful("use_the_connection")).as(result.toString()).isTrue();
    }

}
