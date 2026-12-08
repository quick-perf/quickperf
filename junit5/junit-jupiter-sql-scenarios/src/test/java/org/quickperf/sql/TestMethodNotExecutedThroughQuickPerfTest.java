/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.sql.config.MemoryDataSourceBuilder;

import javax.sql.DataSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

// An interceptor registered before QuickPerf can execute the test method itself and skip the invocation: the QuickPerf
// interceptor is then not executed, and nothing would be checked
class TestMethodNotExecutedThroughQuickPerfTest {

    // Without the start of the message, which names the extension under test
    private static final String NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE =
            "did not execute the test method, so it checked no performance property";

    private static final String SELECT_PROPERTY_NOT_RESPECTED =
            "You may think that <2> select statements were sent to the database";

    private static final DataSource DATA_SOURCE =
            aDataSourceBuilder().buildProxy(MemoryDataSourceBuilder.aDataSource().build());

    // Executes the test method, each test template invocation and the test factory method itself, and skips the
    // invocation, but proceeds with the dynamic tests
    static class ExecutingTheTestMethodItself implements InvocationInterceptor {

        @Override
        public void interceptTestMethod(Invocation<Void> invocation
                                      , ReflectiveInvocationContext<Method> invocationContext
                                      , ExtensionContext extensionContext) throws Throwable {
            executeItself(invocation, invocationContext);
        }

        @Override
        public void interceptTestTemplateMethod(Invocation<Void> invocation
                                              , ReflectiveInvocationContext<Method> invocationContext
                                              , ExtensionContext extensionContext) throws Throwable {
            executeItself(invocation, invocationContext);
        }

        @Override
        public <T> T interceptTestFactoryMethod(Invocation<T> invocation
                                              , ReflectiveInvocationContext<Method> invocationContext
                                              , ExtensionContext extensionContext) throws Throwable {
            return executeItself(invocation, invocationContext);
        }

        @SuppressWarnings("unchecked")
        private static <T> T executeItself(Invocation<T> invocation
                                         , ReflectiveInvocationContext<Method> invocationContext) throws Throwable {
            Method method = invocationContext.getExecutable();
            method.setAccessible(true);
            try {
                return (T) method.invoke(invocationContext.getTarget().get(), invocationContext.getArguments().toArray());
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            } finally {
                invocation.skip();
            }
        }

    }

    @ExtendWith(ExecutingTheTestMethodItself.class)
    @QuickPerfUnderTest
    static class TestMethodExecutedByAnExtensionRegisteredBeforeQuickPerf {

        @ExpectSelect(2)
        @Test
        void execute_a_select() {
            executeASelect();
        }

    }

    @Test
    void should_fail_a_test_whose_method_was_not_executed_through_quickperf() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(TestMethodExecutedByAnExtensionRegisteredBeforeQuickPerf.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).isOne();
        assertThat(errorReport).contains("ExtensionConfigurationException")
                               .contains(nameOfTheExtensionUnderTest() + " " + NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE)
                               .contains("Register QuickPerf first")
                               .doesNotContain(SELECT_PROPERTY_NOT_RESPECTED);

    }

    // As the message names it, so that the user knows which extension did not check the test
    private static String nameOfTheExtensionUnderTest() {
        String extensionClassName = QuickPerfExtensionForwarder.findExtensionUnderTest().getName();
        return extensionClassName.startsWith("org.quickperf.junit6.")
             ? "The QuickPerf JUnit 6 extension (quick-perf-junit6)"
             : "The QuickPerf JUnit 5 extension (quick-perf-junit5)";
    }

    @ExtendWith(ExecutingTheTestMethodItself.class)
    @QuickPerfUnderTest
    static class TestTemplateExecutedByAnExtensionRegisteredBeforeQuickPerf {

        @ExpectSelect(2)
        @RepeatedTest(2)
        void execute_a_select() {
            executeASelect();
        }

    }

    @Test
    void should_fail_each_test_template_invocation_whose_method_was_not_executed_through_quickperf() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(TestTemplateExecutedByAnExtensionRegisteredBeforeQuickPerf.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).isEqualTo(2);
        assertThat(errorReport).contains(NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE)
                               .doesNotContain(SELECT_PROPERTY_NOT_RESPECTED);

    }

    @ExtendWith(ExecutingTheTestMethodItself.class)
    @QuickPerfUnderTest
    static class TestFactoryExecutedByAnExtensionRegisteredBeforeQuickPerf {

        @ExpectSelect(2)
        @TestFactory
        DynamicTest execute_a_select() {
            return DynamicTest.dynamicTest("Dynamic test", () -> executeASelect());
        }

    }

    @Test
    void should_check_the_dynamic_tests_of_a_test_factory_executed_by_an_extension_registered_before_quickperf() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(TestFactoryExecutedByAnExtensionRegisteredBeforeQuickPerf.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).isOne();
        assertThat(errorReport).contains(SELECT_PROPERTY_NOT_RESPECTED)
                               .doesNotContain(NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE);

    }

    @ExtendWith(ExecutingTheTestMethodItself.class)
    @QuickPerfUnderTest
    static class FailingTestMethodExecutedByAnExtensionRegisteredBeforeQuickPerf {

        @ExpectSelect(2)
        @Test
        void execute_a_select_and_fail() {
            executeASelect();
            throw new AssertionError("Failure of the test method");
        }

    }

    @Test
    void should_only_report_the_failure_of_a_test_method_not_executed_through_quickperf() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(FailingTestMethodExecutedByAnExtensionRegisteredBeforeQuickPerf.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).isOne();
        assertThat(errorReport).contains("Failure of the test method")
                               .doesNotContain(NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE);

    }

    @ExtendWith(ExecutingTheTestMethodItself.class)
    @QuickPerfUnderTest
    static class TestWithQuickPerfDisabledExecutedByAnExtensionRegisteredBeforeQuickPerf {

        @DisableQuickPerf
        @ExpectSelect(2)
        @Test
        void execute_a_select() {
            executeASelect();
        }

    }

    @Test
    void should_not_fail_a_test_with_quickperf_disabled_whose_method_was_not_executed_through_quickperf() {

        // WHEN
        JUnit5TestsResult result = JUnit5Tests.createInstance(
                TestWithQuickPerfDisabledExecutedByAnExtensionRegisteredBeforeQuickPerf.class).run();

        // THEN
        assertThat(result.getNumberOfFailures()).as(result.getErrorReport()).isZero();
        assertThat(result.getNumberOfSucceededTests()).isOne();

    }

    @QuickPerfUnderTest
    @ExtendWith(ExecutingTheTestMethodItself.class)
    static class TestMethodExecutedByAnExtensionRegisteredAfterQuickPerf {

        @ExpectSelect(2)
        @Test
        void execute_a_select() {
            executeASelect();
        }

    }

    @Test
    void should_measure_a_test_method_executed_by_an_extension_registered_after_quickperf() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(TestMethodExecutedByAnExtensionRegisteredAfterQuickPerf.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).isOne();
        assertThat(errorReport).contains(SELECT_PROPERTY_NOT_RESPECTED)
                               .doesNotContain(NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE);

    }

    private static void executeASelect() {
        try (Connection connection = DATA_SOURCE.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("select 1");
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

}
