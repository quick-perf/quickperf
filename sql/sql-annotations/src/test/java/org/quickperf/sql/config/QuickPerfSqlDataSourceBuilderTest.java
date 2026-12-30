/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.NoOpQueryExecutionListener;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.quickperf.TestExecutionContext;
import org.quickperf.perfrecording.PerfRecord;
import org.quickperf.sql.SqlRecorder;
import org.quickperf.sql.SqlRecorderRegistry;
import org.quickperf.sql.config.library.QuickPerfProxyDataSource;
import org.quickperf.sql.connection.ConnectionListener;
import org.quickperf.sql.connection.ConnectionListenerRegistry;
import org.quickperf.sql.connection.QuickPerfDatabaseConnection;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

public class QuickPerfSqlDataSourceBuilderTest {

    private final ConnectionListener connectionListener = mock(ConnectionListener.class);

    private final ExecutionRecorder executionRecorder = new ExecutionRecorder();

    @Before
    public void registerAConnectionListenerAndASqlRecorder() {
        ConnectionListenerRegistry.INSTANCE.register(connectionListener);
        SqlRecorderRegistry.INSTANCE.register(executionRecorder);
    }

    @After
    public void tearDown() {
        // Surefire parallel=all: clear so this test never leaks into siblings.
        ConnectionListenerRegistry.INSTANCE.clear();
        SqlRecorderRegistry.INSTANCE.clear();
    }

    @Test public void
    should_proxy_a_connection_as_a_connection_of_a_quickperf_data_source() {

        // GIVEN
        Connection connection = mock(Connection.class);

        // WHEN
        Connection proxy = proxyConnection(connection);

        // THEN
        assertThat(proxy).isInstanceOf(QuickPerfDatabaseConnection.class);

    }

    @Test public void
    should_report_that_the_proxied_connection_is_obtained() {

        // GIVEN
        Connection connection = mock(Connection.class);

        // WHEN
        Connection proxy = proxyConnection(connection);

        // THEN
        verify(connectionListener).theDatasourceGetsTheConnection(proxy);

    }

    @Test public void
    should_close_the_connection_and_report_it_when_the_proxy_is_closed() throws SQLException {

        // GIVEN
        Connection connection = mock(Connection.class);
        Connection proxy = proxyConnection(connection);

        // WHEN
        proxy.close();

        // THEN
        verify(connectionListener).close(proxy);
        verify(connection).close();

    }

    @Test public void
    should_record_the_sql_executed_with_the_proxy() throws SQLException {

        // GIVEN
        Connection proxy = proxyConnection(aConnectionCreatingStatements());

        // WHEN
        proxy.createStatement().execute("select 1");

        // THEN
        assertThat(executionRecorder.getQueries()).containsExactly("select 1");

    }

    // A test executed in a dedicated JVM serializes them: neither can be null.
    @Test public void
    should_give_a_connection_id_and_a_data_source_name_to_the_sql_executions() throws SQLException {

        // GIVEN
        Connection proxy = proxyConnection(aConnectionCreatingStatements());

        // WHEN
        proxy.createStatement().execute("select 1");

        // THEN
        ExecutionInfo executionInfo = executionRecorder.getExecutionInfos().get(0);
        assertThat(executionInfo.getConnectionId()).isNotNull();
        assertThat(executionInfo.getDataSourceName()).isNotNull();

    }

    @Test public void
    should_return_null_for_a_null_connection() {

        // WHEN
        Connection proxy = proxyConnection(null);

        // THEN
        assertThat(proxy).isNull();
        verifyZeroInteractions(connectionListener);

    }

    @Test public void
    should_not_proxy_a_proxied_connection_again() {

        // GIVEN
        Connection proxy = proxyConnection(mock(Connection.class));

        // WHEN
        Connection proxyOfTheProxy = proxyConnection(proxy);

        // THEN
        assertThat(proxyOfTheProxy).isSameAs(proxy);
        verify(connectionListener, times(1)).theDatasourceGetsTheConnection(any(Connection.class));

    }

    @Test public void
    should_not_proxy_a_connection_of_a_quickperf_data_source_again() throws SQLException {

        // GIVEN
        DataSource quickPerfDataSource = aDataSourceBuilder().buildProxy(aDataSourceHandingOver(mock(Connection.class)));
        Connection quickPerfConnection = quickPerfDataSource.getConnection();

        // WHEN
        Connection proxy = proxyConnection(quickPerfConnection);

        // THEN
        assertThat(proxy).isSameAs(quickPerfConnection);
        verify(connectionListener, times(1)).theDatasourceGetsTheConnection(any(Connection.class));

    }

    @Test public void
    should_record_the_sql_once_through_a_quickperf_data_source_handing_over_a_proxied_connection() throws SQLException {

        // GIVEN: as a connection pool handing over proxied connections, proxied with buildProxy by the application
        Connection proxiedConnection = proxyConnection(aConnectionCreatingStatements());
        DataSource quickPerfDataSource = aDataSourceBuilder().buildProxy(aDataSourceHandingOver(proxiedConnection));

        // WHEN
        quickPerfDataSource.getConnection().createStatement().execute("select 1");

        // THEN
        assertThat(executionRecorder.getQueries()).containsExactly("select 1");
        verify(connectionListener, times(1)).theDatasourceGetsTheConnection(any(Connection.class));

    }

    // As a Spring context that starts while another test uses the same proxy
    @Test public void
    should_accept_a_new_listener_during_the_execution_of_a_statement() throws SQLException {

        // GIVEN
        final ProxyDataSource proxyDataSource = aDataSourceBuilder().buildProxy(aDataSourceHandingOver(aConnectionCreatingStatements()));
        proxyDataSource.addListener(new NoOpQueryExecutionListener() {
            @Override
            public void beforeQuery(ExecutionInfo executionInfo, List<QueryInfo> queries) {
                proxyDataSource.addListener(new NoOpQueryExecutionListener());
            }
        });

        // WHEN
        proxyDataSource.getConnection().createStatement().execute("select 1");

        // THEN
        assertThat(executionRecorder.getQueries()).containsExactly("select 1");

    }

    // As the Quarkus extension does with the connections of the Agroal pool
    private static Connection proxyConnection(Connection connection) {
        QuickPerfProxyDataSource proxyDataSource = (QuickPerfProxyDataSource) aDataSourceBuilder().buildProxy(null);
        return proxyDataSource.proxy(connection);
    }

    private static Connection aConnectionCreatingStatements() throws SQLException {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        when(connection.createStatement()).thenReturn(statement);
        return connection;
    }

    private static DataSource aDataSourceHandingOver(Connection connection) throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        when(dataSource.getConnection()).thenReturn(connection);
        return dataSource;
    }

    private static class ExecutionRecorder implements SqlRecorder<PerfRecord> {

        // Filled by the thread of the test, which executes the SQL
        private final List<ExecutionInfo> executionInfos = new ArrayList<>();

        private final List<String> queries = new ArrayList<>();

        @Override
        public void addQueryExecution(ExecutionInfo execInfo, List<QueryInfo> queries) {
            executionInfos.add(execInfo);
            for (QueryInfo query : queries) {
                this.queries.add(query.getQuery());
            }
        }

        List<ExecutionInfo> getExecutionInfos() {
            return executionInfos;
        }

        List<String> getQueries() {
            return queries;
        }

        @Override
        public void startRecording(TestExecutionContext testExecutionContext) { }

        @Override
        public void stopRecording(TestExecutionContext testExecutionContext) { }

        @Override
        public PerfRecord findRecord(TestExecutionContext testExecutionContext) {
            return PerfRecord.NONE;
        }

        @Override
        public void cleanResources() { }

    }

}
