/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.junit.Test;
import org.mockito.Mockito;
import org.quickperf.sql.connection.stack.StackTraceDisplayConfig;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.*;

public class ConnectionEventsProfilerTest {

    @Test public void
    should_profile_a_connection_method_with_no_argument() {

        // GIVEN
        StringWriter stringWriter = new StringWriter();
        ConnectionEventsProfiler connectionEventsProfiler
                = buildAConnectionEventsProfiler(stringWriter);
        connectionEventsProfiler.start();

        // WHEN
        Connection aConnection = Mockito.mock(Connection.class);
        connectionEventsProfiler.close(aConnection);

        // THEN
        String outputAsString = stringWriter.toString();
        String expectedResult = "java.sql.Connection.close()" + System.lineSeparator();
        assertThat(outputAsString).endsWith(expectedResult);

    }

    @Test public void
    should_profile_a_connection_method_with_one_argument() {

        // GIVEN
        StringWriter stringWriter = new StringWriter();
        ConnectionEventsProfiler connectionEventsProfiler
                = buildAConnectionEventsProfiler(stringWriter);
        connectionEventsProfiler.start();

        // WHEN
        Connection aConnection = Mockito.mock(Connection.class);
        connectionEventsProfiler.prepareStatement(aConnection, "SELECT col FROM table");

        // THEN
        String outputAsString = stringWriter.toString();
        String expectedResult = "prepareStatement(String sql)"
                              + " [sql: " +  "SELECT col FROM table" + "]"
                              + System.lineSeparator();
        assertThat(outputAsString).endsWith(expectedResult);

    }

    private ConnectionEventsProfiler buildAConnectionEventsProfiler(StringWriter stringWriter) {
        Level aLevel = Level.TRACE;
        StackTraceDisplayConfig aStacktraceDisplayConfig = StackTraceDisplayConfig.noStackTrace();
        PrintWriter writer = new PrintWriter(stringWriter);
        ProfilingParameters profilingParameters = new ProfilingParameters(aLevel, aStacktraceDisplayConfig, writer);
        ConnectionEventsProfiler connectionEventsProfiler = new ConnectionEventsProfiler(profilingParameters);
        return connectionEventsProfiler;
    }

    @Test public void
    should_profile_a_connection_method_with_several_arguments() {

        // GIVEN
        StringWriter stringWriter = new StringWriter();
        ConnectionEventsProfiler connectionEventsProfiler
                = buildAConnectionEventsProfiler(stringWriter);
        connectionEventsProfiler.start();

        // WHEN
        Connection aConnection = Mockito.mock(Connection.class);
        connectionEventsProfiler.createStatement( aConnection, ResultSet.TYPE_FORWARD_ONLY
                                                , ResultSet.CONCUR_READ_ONLY);

        // THEN
        String outputAsString = stringWriter.toString();
        String expectedResult
                = "createStatement(int resultSetType, int resultSetConcurrency) [resultSetType: "
                + ResultSet.TYPE_FORWARD_ONLY + ", resultSetConcurrency: " + ResultSet.CONCUR_READ_ONLY + "]"
                + System.lineSeparator();
        assertThat(outputAsString).endsWith(expectedResult);

    }

    @Test public void
    should_profile_the_isolation_level_of_a_connection_without_quick_perf_proxy() throws SQLException {

        // GIVEN
        StringWriter stringWriter = new StringWriter();
        ConnectionEventsProfiler connectionEventsProfiler
                = buildAConnectionEventsProfiler(stringWriter);
        connectionEventsProfiler.start();

        Connection aConnection = Mockito.mock(Connection.class);
        Mockito.when(aConnection.getTransactionIsolation()).thenReturn(Connection.TRANSACTION_READ_COMMITTED);

        // WHEN
        connectionEventsProfiler.setTransactionIsolation(aConnection, Connection.TRANSACTION_READ_COMMITTED);
        connectionEventsProfiler.commit(aConnection);

        // THEN
        assertThat(stringWriter.toString())
                .contains("setTransactionIsolation(int level) [level: 2 (transaction_read_committed)]")
                .contains("commit() [isolation: transaction_read_committed]");

    }

}