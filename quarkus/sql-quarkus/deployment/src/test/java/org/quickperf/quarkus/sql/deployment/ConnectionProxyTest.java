/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.QuarkusUnitTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.quickperf.sql.connection.QuickPerfDatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ConnectionProxyTest {

    // No QuickPerf JUnit extension on the class path of this module: the extension warns about it
    @RegisterExtension
    static final QuarkusUnitTest TEST = new QuarkusUnitTest()
            .withEmptyApplication()
            .overrideConfigKey("quarkus.datasource.db-kind", "h2")
            .overrideConfigKey("quarkus.datasource.jdbc.url", "jdbc:h2:mem:quickperf;DB_CLOSE_DELAY=-1")
            .setLogRecordPredicate(record -> record.getMessage() != null && record.getMessage().contains("[QUICK PERF]"))
            .assertLogRecords(records -> assertThat(records.stream().anyMatch(
                    record -> record.getMessage().contains("no QuickPerf JUnit extension"))).as(records.toString()).isTrue());

    @Inject
    AgroalDataSource dataSource;

    @Test
    public void should_hand_out_quickperf_connections() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection).isInstanceOf(QuickPerfDatabaseConnection.class);
        }
    }

    // This module has no quarkus-vertx-http, which gives the HTTP requests to QuickPerf
    @Test
    public void should_execute_sql_in_an_application_without_http() throws SQLException {
        assertThatThrownBy(() -> Class.forName("io.quarkus.vertx.http.runtime.CurrentVertxRequest", false
                , Thread.currentThread().getContextClassLoader())).isInstanceOf(ClassNotFoundException.class);
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            assertThat(statement.execute("select 1")).isTrue();
        }
    }

}
