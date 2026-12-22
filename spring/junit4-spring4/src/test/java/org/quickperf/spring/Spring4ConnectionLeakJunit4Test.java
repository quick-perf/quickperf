/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring;

import org.junit.After;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.jvm.JVM;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.spring.connectionleak.TwoDataSources;
import org.quickperf.spring.junit4.QuickPerfSpringRunner;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.TestExecutionListeners.MergeMode;
import org.springframework.test.context.junit4.AbstractTransactionalJUnit4SpringContextTests;
import org.springframework.test.context.junit4.rules.SpringClassRule;
import org.springframework.test.context.junit4.rules.SpringMethodRule;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assume.assumeTrue;
import static org.junit.experimental.results.PrintableResult.testResult;

public class Spring4ConnectionLeakJunit4Test {

    private static final String SELECT = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES";

    @Before
    public void assume_that_the_jvm_is_older_than_java_16() {
        assumeTrue(JVM.INSTANCE.version.isLessThanTo16());
    }

    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    @Transactional
    public static class ConnectionOpenUntilTheEndOfTheTestTransaction {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @ExpectNoConnectionLeak
        @Test
        public void test() {
            new JdbcTemplate(secondDataSource).queryForObject(SELECT, Integer.class);
        }

    }

    @Test public void
    should_not_report_a_connection_that_spring_closes_at_the_end_of_the_test_transaction() {

        // GIVEN
        Class<?> testClass = ConnectionOpenUntilTheEndOfTheTestTransaction.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    @Transactional
    public static class ConnectionOpenUntilTheEndOfTheTestTransactionWithSpringRules {

        @ClassRule
        public static final SpringClassRule SPRING_CLASS_RULE = new SpringClassRule();

        @Rule
        public final SpringMethodRule springMethodRule = new SpringMethodRule();

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @ExpectNoConnectionLeak
        @Test
        public void test() {
            new JdbcTemplate(secondDataSource).queryForObject(SELECT, Integer.class);
        }

    }

    @Test public void
    should_not_report_a_connection_that_spring_closes_at_the_end_of_the_test_transaction_with_spring_rules() {

        // GIVEN
        Class<?> testClass = ConnectionOpenUntilTheEndOfTheTestTransactionWithSpringRules.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    // The superclass declares test execution listeners, which replace the default ones
    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    @TestExecutionListeners(listeners = {}, inheritListeners = false, mergeMode = MergeMode.MERGE_WITH_DEFAULTS)
    public static class DefaultListenersRestoredInASubclassOfASpringBaseClass
            extends AbstractTransactionalJUnit4SpringContextTests {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @ExpectNoConnectionLeak
        @Test
        public void test() {
            new JdbcTemplate(secondDataSource).queryForObject(SELECT, Integer.class);
        }

    }

    @Test public void
    should_not_report_a_connection_closed_by_spring_if_a_subclass_restores_the_default_listeners() {

        // GIVEN
        Class<?> testClass = DefaultListenersRestoredInASubclassOfASpringBaseClass.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    @Transactional
    public static class ConnectionNeverClosed {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @ExpectNoConnectionLeak
        @Test
        public void test() throws SQLException {
            secondDataSource.getConnection();
        }

    }

    @Test public void
    should_report_a_connection_never_closed() {

        // GIVEN
        Class<?> testClass = ConnectionNeverClosed.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("[PERF] Database connection leak");

    }

    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    @Transactional
    public static class ConnectionOfAnAbortedTest {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @ExpectNoConnectionLeak
        @Test
        public void test() throws SQLException {
            Connection connection = secondDataSource.getConnection();
            assumeTrue(false);
            connection.close();
        }

    }

    @Test public void
    should_not_report_the_connection_of_an_aborted_test() {

        // GIVEN
        Class<?> testClass = ConnectionOfAnAbortedTest.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    public static class ConnectionClosedAfterTheTestMethodWithoutTestTransaction {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        private Connection connection;

        @ExpectNoConnectionLeak
        @Test
        public void test() throws SQLException {
            connection = secondDataSource.getConnection();
        }

        @After
        public void closeConnection() throws SQLException {
            connection.close();
        }

    }

    @Test public void
    should_look_for_a_leak_at_the_end_of_the_test_method_without_test_transaction() {

        // GIVEN
        Class<?> testClass = ConnectionClosedAfterTheTestMethodWithoutTestTransaction.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("[PERF] Database connection leak");

    }

    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    public static class ConnectionNeverClosedInASubclassOfASpringBaseClass
            extends AbstractTransactionalJUnit4SpringContextTests {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @ExpectNoConnectionLeak
        @Test
        public void test() throws SQLException {
            secondDataSource.getConnection();
        }

    }

    @Test public void
    should_report_a_connection_never_closed_without_the_quick_perf_test_execution_listener() {

        // GIVEN
        Class<?> testClass = ConnectionNeverClosedInASubclassOfASpringBaseClass.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("[PERF] Database connection leak");

    }

    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    @Transactional
    public static class ConnectionOpenUntilTheEndOfTheTestTransactionInADedicatedJvm {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @HeapSize(value = 50, unit = AllocationUnit.MEGA_BYTE)
        @ExpectNoConnectionLeak
        @Test
        public void test() {
            new JdbcTemplate(secondDataSource).queryForObject(SELECT, Integer.class);
        }

    }

    @Test public void
    should_not_report_a_connection_that_spring_closes_at_the_end_of_the_test_transaction_in_a_dedicated_jvm() {

        // GIVEN
        Class<?> testClass = ConnectionOpenUntilTheEndOfTheTestTransactionInADedicatedJvm.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();

    }

    @RunWith(QuickPerfSpringRunner.class)
    @ContextConfiguration(classes = TwoDataSources.class)
    @Transactional
    public static class ConnectionNeverClosedInADedicatedJvm {

        @Autowired
        @Qualifier("secondDataSource")
        private DataSource secondDataSource;

        @HeapSize(value = 50, unit = AllocationUnit.MEGA_BYTE)
        @ExpectNoConnectionLeak
        @Test
        public void test() throws SQLException {
            secondDataSource.getConnection();
        }

    }

    @Test public void
    should_report_a_connection_never_closed_in_a_dedicated_jvm() {

        // GIVEN
        Class<?> testClass = ConnectionNeverClosedInADedicatedJvm.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("[PERF] Database connection leak");

    }

}
