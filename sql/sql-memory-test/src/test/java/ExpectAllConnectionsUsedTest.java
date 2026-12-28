/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.h2.jdbcx.JdbcDataSource;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.rules.TestRule;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.sql.Book;
import org.quickperf.sql.annotation.AllowUnusedConnections;
import org.quickperf.sql.annotation.ExpectAllConnectionsUsed;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.quickperf.sql.annotation.ProfileConnection;
import org.quickperf.sql.connection.ConnectionListenerRegistry;
import org.quickperf.sql.connection.UnusedConnectionListener;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

public class ExpectAllConnectionsUsedTest {

    private static final DataSource DATA_SOURCE = buildDataSource();

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectAllConnectionsUsed
    public static class UnusedConnections {

        @Test
        public void connection_closed_without_being_used() throws SQLException {
            DATA_SOURCE.getConnection().close();
        }

        @Test
        public void connection_got_from_user_name_and_password() throws SQLException {
            DATA_SOURCE.getConnection("qp", "").close();
        }

        // The profiler reads the isolation level of the connection: this is not a use of the connection by the test
        @ProfileConnection
        @Test
        public void jdbc_transaction_without_sql() throws SQLException {
            try (Connection connection = DATA_SOURCE.getConnection()) {
                connection.setReadOnly(true);
                connection.setTransactionIsolation(connection.getTransactionIsolation());
                connection.setAutoCommit(false);
                connection.commit();
                connection.setAutoCommit(true);
            }
        }

        @Test
        public void unused_connection_between_two_used_ones() throws SQLException {
            executeASelect();
            DATA_SOURCE.getConnection().close();
            executeASelect();
        }

    }

    @Test public void
    should_fail_if_a_connection_is_not_used() {

        // GIVEN
        Class<?> testClass = UnusedConnections.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isEqualTo(4);
        assertThat(testResult.toString())
                .contains("[PERF] Database connection obtained but not used")
                .doesNotContain("If Spring manages the transaction");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectAllConnectionsUsed
    public static class AllConnectionsUsed {

        @Test
        public void no_connection() { }

        @Test
        public void rolled_back_transaction_with_sql() throws SQLException {
            try (Connection connection = DATA_SOURCE.getConnection();
                 Statement statement = connection.createStatement()) {
                connection.setAutoCommit(false);
                statement.executeQuery("select 1");
                connection.rollback();
            }
        }

        // It can still be used. ExpectNoConnectionLeak reports it if it is never closed.
        @Test
        public void open_connection() throws SQLException {
            DATA_SOURCE.getConnection();
        }

    }

    @Test public void
    should_not_fail_without_an_unused_connection() {

        // GIVEN
        Class<?> testClass = AllConnectionsUsed.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectAllConnectionsUsed
    public static class UnusedConnectionAllowedOnMethod {

        @AllowUnusedConnections(comment = "Only checks that the database is available")
        @Test
        public void connection_closed_without_being_used() throws SQLException {
            DATA_SOURCE.getConnection().close();
        }

    }

    @Test public void
    should_not_fail_if_an_unused_connection_is_allowed() {

        // GIVEN
        Class<?> testClass = UnusedConnectionAllowedOnMethod.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectAllConnectionsUsed
    @ExpectNoConnectionLeak
    public static class ConnectionLeakWithUnusedConnectionAllowed {

        @AllowUnusedConnections
        @Test
        public void connection_neither_used_nor_closed() throws SQLException {
            DATA_SOURCE.getConnection();
        }

    }

    @Test public void
    should_still_detect_a_connection_leak_if_an_unused_connection_is_allowed() {

        // GIVEN
        Class<?> testClass = ConnectionLeakWithUnusedConnectionAllowed.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isOne();
        assertThat(testResult.toString()).contains("Database connection leak");

    }

    // The listener would keep the connections of the next tests executed by this thread
    @Test public void
    should_not_listen_to_the_connections_after_the_test() {

        // WHEN
        testResult(AllConnectionsUsed.class);

        // THEN
        assertThat(ConnectionListenerRegistry.INSTANCE.getConnectionListenerOfType(UnusedConnectionListener.class))
                .isNull();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class UnusedConnectionsObtainedOutsideTheTestMethod {

        private Connection connection;

        @Before
        public void before() throws SQLException {
            connection = DATA_SOURCE.getConnection();
        }

        @ExpectAllConnectionsUsed
        @Test
        public void test() throws SQLException {
            connection.commit();
            connection.rollback();
            connection.close();
        }

        @After
        public void after() throws SQLException {
            DATA_SOURCE.getConnection().close();
        }

    }

    @Test public void
    should_not_fail_if_an_unused_connection_is_obtained_before_or_after_the_test_method() {

        // GIVEN
        Class<?> testClass = UnusedConnectionsObtainedOutsideTheTestMethod.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class UnusedConnectionsObtainedInAFailedAttempt {

        private Connection connection;

        @Rule
        public TestRule retryOnFailure = new TestAbortedByAnAssumptionTest.RetryOnFailure();

        @ExpectAllConnectionsUsed
        @Test
        public void test() throws SQLException {
            if (connection == null) {
                connection = DATA_SOURCE.getConnection();
                DATA_SOURCE.getConnection().close();
                throw new AssertionError("Failure of the first attempt");
            }
            connection.close();
        }

    }

    @Test public void
    should_not_fail_if_the_unused_connections_of_a_retried_test_are_obtained_in_a_failed_attempt() {

        // GIVEN
        Class<?> testClass = UnusedConnectionsObtainedInAFailedAttempt.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class HibernateTransactionWithoutSql extends SqlTestBase {
        @ExpectAllConnectionsUsed
        @Test
        public void test() {
            executeInATransaction(entityManager -> { });
        }
    }

    @Test public void
    should_fail_if_a_hibernate_transaction_executes_no_sql() {

        // GIVEN
        Class<?> testClass = HibernateTransactionWithoutSql.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isOne();
        assertThat(testResult.toString()).contains("[PERF] Database connection obtained but not used");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class HibernateTransactionWithSql extends SqlTestBase {
        @ExpectAllConnectionsUsed
        @Test
        public void test() {
            executeInATransaction(entityManager -> entityManager.find(Book.class, 1L));
        }
    }

    @Test public void
    should_not_fail_if_a_hibernate_transaction_executes_sql() {

        // GIVEN
        Class<?> testClass = HibernateTransactionWithSql.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class UnusedConnectionInNewJvm {
        @ExpectAllConnectionsUsed
        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void test() throws SQLException {
            DATA_SOURCE.getConnection().close();
        }
    }

    @Test public void
    should_fail_if_a_connection_is_not_used_in_new_jvm() {

        // GIVEN
        Class<?> testClass = UnusedConnectionInNewJvm.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isOne();
        assertThat(testResult.toString())
                .contains("[PERF] Database connection obtained but not used")
                .doesNotContain("If Spring manages the transaction");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class UsedConnectionInNewJvm {
        @ExpectAllConnectionsUsed
        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void test() throws SQLException {
            executeASelect();
        }
    }

    @Test public void
    should_not_fail_if_the_connection_is_used_in_new_jvm() {

        // GIVEN
        Class<?> testClass = UsedConnectionInNewJvm.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    private static void executeASelect() throws SQLException {
        try (Connection connection = DATA_SOURCE.getConnection();
             PreparedStatement statement = connection.prepareStatement("select 1")) {
            statement.executeQuery();
        }
    }

    private static DataSource buildDataSource() {
        JdbcDataSource h2DataSource = new JdbcDataSource();
        h2DataSource.setURL("jdbc:h2:mem:unused-connection-test");
        h2DataSource.setUser("qp");
        h2DataSource.setPassword("");
        return aDataSourceBuilder().buildProxy(h2DataSource);
    }

}
