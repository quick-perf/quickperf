/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.h2.jdbcx.JdbcConnectionPool;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.sql.annotation.ProfileConnection;
import org.quickperf.sql.config.library.QuickPerfProxyDataSource;
import org.quickperf.sql.connection.Level;
import org.quickperf.writer.WriterFactory;

import javax.sql.DataSource;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

public class ProxiedConnectionTest {

    // Wraps no data source: it only proxies the connections of the pool, as the Quarkus extension does
    private static final QuickPerfProxyDataSource PROXY_DATA_SOURCE =
            (QuickPerfProxyDataSource) aDataSourceBuilder().buildProxy(null);

    // Shared by the test classes: a connection reports its events to the listeners of the test getting it.
    private static final PoolHandingOverProxiedConnections POOL = new PoolHandingOverProxiedConnections();

    @RunWith(QuickPerfJUnitRunner.class)
    public static class OneSelect {
        @ExpectSelect(1)
        @Test
        public void execute_one_select() throws SQLException {
            executeOneSelect(POOL);
        }
    }

    @Test public void
    should_count_a_select_executed_with_a_proxied_connection() {

        // GIVEN
        Class<?> testClass = OneSelect.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class SelectNotExpected {
        @ExpectSelect(0)
        @Test
        public void execute_one_select() throws SQLException {
            executeOneSelect(POOL);
        }
    }

    @Test public void
    should_fail_if_a_select_executed_with_a_proxied_connection_is_not_expected() {

        // GIVEN
        Class<?> testClass = SelectNotExpected.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString())
                .contains("You may think that <0> select statement was sent to the database")
                .contains("But there is in fact <1>...");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class OneSelectInANewJvm {
        @ExpectSelect(1)
        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void execute_one_select() throws SQLException {
            executeOneSelect(POOL);
        }
    }

    @Test public void
    should_count_a_select_executed_with_a_proxied_connection_in_a_new_jvm() {

        // GIVEN
        Class<?> testClass = OneSelectInANewJvm.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    public static class ProxiedTwiceProfilingWriter implements WriterFactory {
        static final String FILE_PATH = profilingFilePath("connection-proxied-twice-profiling.txt");
        @Override
        public Writer buildWriter() throws IOException {
            return new FileWriter(FILE_PATH);
        }
    }

    // The SQL count alone would not reveal a second proxy: the SQL listener of QuickPerf already ignores the SQL
    // executed through an inner QuickPerf proxy. The connection events of a second proxy would be profiled.
    @RunWith(QuickPerfJUnitRunner.class)
    public static class OneSelectWithAConnectionProxiedTwice {
        @ExpectSelect(1)
        @ProfileConnection(level = Level.TRACE, writerFactory = ProxiedTwiceProfilingWriter.class)
        @Test
        public void execute_one_select() throws SQLException {
            try (Connection connection = PROXY_DATA_SOURCE.proxy(POOL.getConnection());
                 PreparedStatement statement = connection.prepareStatement("select 1")) {
                statement.executeQuery();
            }
        }
    }

    @Test public void
    should_record_the_sql_and_the_connection_events_once_if_the_connection_is_proxied_twice() throws IOException {

        // GIVEN
        Class<?> testClass = OneSelectWithAConnectionProxiedTwice.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

        List<String> profilingLines = Files.readAllLines(Paths.get(ProxiedTwiceProfilingWriter.FILE_PATH));
        String connectionId = connectionIdOf(profilingLines.get(0));
        assertThat(profilingLines).containsExactly(
                connectionId + " - javax.sql.DataSource.getConnection()"
              , connectionId + " - java.sql.Connection.prepareStatement(String sql) [sql: select 1]"
              , connectionId + " - java.sql.Connection.close()");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class OneSelectThroughAQuickPerfProxyOfThePool {
        @ExpectSelect(1)
        @Test
        public void execute_one_select() throws SQLException {
            executeOneSelect(aDataSourceBuilder().buildProxy(POOL));
        }
    }

    @Test public void
    should_count_a_select_once_through_a_quickperf_proxy_of_a_pool_handing_over_proxied_connections() {

        // GIVEN
        Class<?> testClass = OneSelectThroughAQuickPerfProxyOfThePool.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ConnectionLeak {
        @ExpectNoConnectionLeak
        @Test
        public void execute_one_select_without_closing_the_connection() throws SQLException {
            Connection connection = POOL.getConnection();
            try (PreparedStatement statement = connection.prepareStatement("select 1")) {
                statement.executeQuery();
            }
        }
    }

    @Test public void
    should_detect_the_leak_of_a_proxied_connection() {

        // GIVEN
        Class<?> testClass = ConnectionLeak.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("Database connection leak");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class NoConnectionLeak {
        @ExpectNoConnectionLeak
        @Test
        public void execute_one_select() throws SQLException {
            executeOneSelect(POOL);
        }
    }

    @Test public void
    should_not_detect_a_leak_if_the_proxied_connection_is_closed() {

        // GIVEN
        Class<?> testClass = NoConnectionLeak.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    // Run by the QuickPerf runner, so that the events of the connection go only to the listeners of this test, and
    // not to those of the tests executed at the same time.
    @RunWith(QuickPerfJUnitRunner.class)
    public static class ConnectionGivenBackToThePool {
        @ExpectNoConnectionLeak
        @Test
        public void close_a_proxied_connection() throws SQLException {
            PoolHandingOverProxiedConnections pool = new PoolHandingOverProxiedConnections();
            try {
                pool.getConnection().close();
                assertThat(pool.getActiveConnections()).isZero();
            } finally {
                pool.dispose();
            }
        }
    }

    @Test public void
    should_give_the_connection_back_to_the_pool_when_the_proxied_connection_is_closed() {

        // GIVEN
        Class<?> testClass = ConnectionGivenBackToThePool.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    private static String profilingFilePath(String fileName) {
        return Paths.get("target").toFile().getAbsolutePath() + File.separator + fileName;
    }

    public static class ProfilingWriter implements WriterFactory {
        static final String FILE_PATH = profilingFilePath("proxied-connection-profiling.txt");
        @Override
        public Writer buildWriter() throws IOException {
            return new FileWriter(FILE_PATH);
        }
    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ProfileConnectionEvents {
        @ProfileConnection(level = Level.TRACE, writerFactory = ProfilingWriter.class)
        @Test
        public void execute_one_select() throws SQLException {
            executeOneSelect(POOL);
        }
    }

    @Test public void
    should_profile_the_events_of_a_proxied_connection_once() throws IOException {

        // GIVEN
        Class<?> testClass = ProfileConnectionEvents.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

        List<String> profilingLines = Files.readAllLines(Paths.get(ProfilingWriter.FILE_PATH));
        String connectionId = connectionIdOf(profilingLines.get(0));
        assertThat(profilingLines).containsExactly(
                connectionId + " - javax.sql.DataSource.getConnection()"
              , connectionId + " - java.sql.Connection.prepareStatement(String sql) [sql: select 1]"
              , connectionId + " - java.sql.Connection.close()");

    }

    public static class StackTraceProfilingWriter implements WriterFactory {
        static final String FILE_PATH = profilingFilePath("proxied-connection-stack-trace-profiling.txt");
        @Override
        public Writer buildWriter() throws IOException {
            return new FileWriter(FILE_PATH);
        }
    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ProfileConnectionWithStackTrace {
        @ProfileConnection(level = Level.TRACE, displayStackTrace = true, writerFactory = StackTraceProfilingWriter.class)
        @Test
        public void execute_one_select() throws SQLException {
            try (Connection connection = POOL.getConnection();
                 PreparedStatement statement = connection.prepareStatement("select 1")) {
                statement.executeQuery();
            }
        }
    }

    @Test public void
    should_display_the_stack_traces_of_a_proxied_connection_from_the_pool() throws IOException {

        // GIVEN
        Class<?> testClass = ProfileConnectionWithStackTrace.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

        List<String> profilingLines = new ArrayList<>();
        for (String line : Files.readAllLines(Paths.get(StackTraceProfilingWriter.FILE_PATH))) {
            profilingLines.add(line.replaceAll("java:\\d+\\)", "java:lineNumber)"));
        }
        String connectionId = connectionIdOf(profilingLines.get(0));
        String poolElement = "\tProxiedConnectionTest$PoolHandingOverProxiedConnections"
                           + ".getConnection(ProxiedConnectionTest.java:lineNumber)";
        String testMethodElement = "\tProxiedConnectionTest$ProfileConnectionWithStackTrace"
                                 + ".execute_one_select(ProxiedConnectionTest.java:lineNumber)";
        assertThat(profilingLines).containsExactly(
                connectionId + " - javax.sql.DataSource.getConnection()"
              , poolElement
              , testMethodElement
              , connectionId + " - java.sql.Connection.prepareStatement(String sql) [sql: select 1]"
              , testMethodElement
              , connectionId + " - java.sql.Connection.close()"
              , testMethodElement);

    }

    private static String connectionIdOf(String profilingLine) {
        return profilingLine.substring(0, profilingLine.indexOf(" - "));
    }

    private static void executeOneSelect(DataSource dataSource) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("select 1")) {
            statement.executeQuery();
        }
    }

    // Hands over QuickPerf proxies of its connections, as the Agroal pool does in a Quarkus test with the QuickPerf
    // extension.
    private static class PoolHandingOverProxiedConnections extends JdbcConnectionPool {

        private static final AtomicInteger DATABASE_COUNTER = new AtomicInteger();

        PoolHandingOverProxiedConnections() {
            super(anH2DataSource());
        }

        private static JdbcDataSource anH2DataSource() {
            JdbcDataSource h2DataSource = new JdbcDataSource();
            h2DataSource.setURL("jdbc:h2:mem:proxied-connection-" + DATABASE_COUNTER.incrementAndGet());
            h2DataSource.setUser("qp");
            h2DataSource.setPassword("");
            return h2DataSource;
        }

        @Override
        public Connection getConnection() throws SQLException {
            return PROXY_DATA_SOURCE.proxy(super.getConnection());
        }

    }

}
