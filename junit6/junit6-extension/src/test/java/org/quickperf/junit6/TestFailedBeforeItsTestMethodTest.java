/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit6;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.sql.annotation.ProfileConnection;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

// The extension fails a test that it cannot execute in its beforeTestExecution callback, after the beforeEach callbacks
// of every extension: after an exception thrown by a beforeEach callback, JUnit calls no other beforeEach callback, but
// calls every afterEach callback. An extension registered after QuickPerf can need its beforeEach callback before its
// afterEach callback. When JUnit does not call the beforeTestExecution callbacks, after a @BeforeEach method or a
// beforeEach callback failing or aborting, the extension fails the test in its afterEach callback.
class TestFailedBeforeItsTestMethodTest {

    private static final String INVALID_STACK_DEPTH =
            "java.lang.IllegalArgumentException: The stackDepth of @ProfileConnection should be a positive value";

    private static final String BEFORE_EACH_METHOD_ABORT =
            "org.opentest4j.TestAbortedException: Assumption failed: a @BeforeEach method aborting the test";

    private static final String BEFORE_EACH_CALLBACK_ABORT =
            "org.opentest4j.TestAbortedException: a beforeEach callback aborting the test";

    private static final String BEFORE_EACH_METHOD_FAILURE =
            "java.lang.IllegalStateException: a @BeforeEach method failing the test";

    // Messages.bothQuickPerfExtensionsRegistered
    private static final String BOTH_EXTENSIONS_REGISTERED =
            "org.junit.jupiter.api.extension.ExtensionConfigurationException: [QUICK PERF] The QuickPerf JUnit 5"
          + " extension (quick-perf-junit5) and the QuickPerf JUnit 6 extension (quick-perf-junit6) are both registered";

    // Records the test classes for which JUnit calls its afterEach callback without its beforeEach callback
    static class ExtensionWithPairedCallbacks implements BeforeEachCallback, AfterEachCallback {

        static final Set<String> CLASSES_WITH_AN_AFTER_EACH_WITHOUT_BEFORE_EACH = ConcurrentHashMap.newKeySet();

        private static final ExtensionContext.Namespace NAMESPACE =
                ExtensionContext.Namespace.create(ExtensionWithPairedCallbacks.class);

        @Override
        public void beforeEach(ExtensionContext context) {
            context.getStore(NAMESPACE).put("beforeEach", Boolean.TRUE);
        }

        @Override
        public void afterEach(ExtensionContext context) {
            // Store.remove, unlike Store.get, does not search the parent contexts
            if (context.getStore(NAMESPACE).remove("beforeEach") == null) {
                CLASSES_WITH_AN_AFTER_EACH_WITHOUT_BEFORE_EACH.add(context.getRequiredTestClass().getName());
            }
        }

    }

    // Marks the context of the test class as quick-perf-junit5 does in its beforeAll callback: see
    // JUnit5ExtensionDetector
    static class MarkingAsQuickPerfJUnit5 implements BeforeAllCallback {

        @Override
        public void beforeAll(ExtensionContext context) {
            context.getStore(ExtensionContext.Namespace.create("org.quickperf.junit"))
                   .put("org.quickperf.junit5.QuickPerfTestExtension", Boolean.TRUE);
        }

    }

    static class AbortingTheTestInBeforeEach implements BeforeEachCallback {

        @Override
        public void beforeEach(ExtensionContext context) {
            Assumptions.abort("a beforeEach callback aborting the test");
        }

    }

    @QuickPerfTest
    @ExtendWith(ExtensionWithPairedCallbacks.class)
    static class InvalidAnnotationValue {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        // Building the context of the test fails
        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    @Test
    void should_fail_a_test_with_an_invalid_annotation_value_after_the_before_each_callbacks() {

        // WHEN
        JUnit5TestsResult result = JUnit5Tests.createInstance(InvalidAnnotationValue.class).run();

        // THEN
        assertThat(result.getNumberOfFailures()).as(result.getErrorReport()).isOne();
        assertThat(result.getErrorReport()).contains(INVALID_STACK_DEPTH)
                                           .doesNotContain("Suppressed");
        assertThat(InvalidAnnotationValue.TEST_METHOD_EXECUTIONS).as("executions of the test method").hasValue(0);
        assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(InvalidAnnotationValue.class);

    }

    // quick-perf-junit5 registered after this extension: this extension, in its beforeAll callback, cannot see it
    @QuickPerfTest
    @ExtendWith(MarkingAsQuickPerfJUnit5.class)
    @ExtendWith(ExtensionWithPairedCallbacks.class)
    static class QuickPerfJUnit5RegisteredAfterQuickPerfJUnit6 {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @Test
        void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    @Test
    void should_fail_a_test_registered_with_both_quickperf_extensions_after_the_before_each_callbacks() {

        // WHEN
        JUnit5TestsResult result = JUnit5Tests.createInstance(QuickPerfJUnit5RegisteredAfterQuickPerfJUnit6.class).run();

        // THEN
        assertThat(result.getNumberOfFailures()).as(result.getErrorReport()).isOne();
        assertThat(result.getErrorReport()).contains(BOTH_EXTENSIONS_REGISTERED)
                                           .doesNotContain("Suppressed");
        assertThat(QuickPerfJUnit5RegisteredAfterQuickPerfJUnit6.TEST_METHOD_EXECUTIONS)
                .as("executions of the test method")
                .hasValue(0);
        assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(
                QuickPerfJUnit5RegisteredAfterQuickPerfJUnit6.class);

    }

    // JUnit registers the instance of a @RegisterExtension field even if @QuickPerfTest has registered the extension,
    // after the extensions of the class annotations
    @QuickPerfTest
    @ExtendWith(ExtensionWithPairedCallbacks.class)
    static class InvalidAnnotationValueWithQuickPerfRegisteredTwice {

        @RegisterExtension
        static QuickPerfTestExtension quickPerfTestExtension = new QuickPerfTestExtension();

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    @Test
    void should_fail_a_test_once_with_quickperf_registered_twice() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(InvalidAnnotationValueWithQuickPerfRegisteredTwice.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).as(errorReport).isOne();
        assertThat(errorReport).containsOnlyOnce(INVALID_STACK_DEPTH)
                               .doesNotContain("Suppressed");
        assertThat(InvalidAnnotationValueWithQuickPerfRegisteredTwice.TEST_METHOD_EXECUTIONS)
                .as("executions of the test method")
                .hasValue(0);
        assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(
                InvalidAnnotationValueWithQuickPerfRegisteredTwice.class);

    }

    @QuickPerfTest
    @ExtendWith(ExtensionWithPairedCallbacks.class)
    static class InvalidAnnotationValueWithABeforeEachMethodAborting {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @BeforeEach
        void abort_the_test() {
            Assumptions.assumeTrue(false, "a @BeforeEach method aborting the test");
        }

        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    // JUnit calls no beforeTestExecution callback after an abort in a @BeforeEach method: without a failure, the test
    // would be reported as skipped
    @Test
    void should_fail_a_test_with_an_invalid_annotation_value_whose_before_each_method_aborts() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(InvalidAnnotationValueWithABeforeEachMethodAborting.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).as(errorReport).isOne();
        assertThat(result.getNumberOfAbortedTests()).as("aborted tests").isZero();
        assertThat(errorReport).containsOnlyOnce(INVALID_STACK_DEPTH)
                               .contains("Suppressed: " + BEFORE_EACH_METHOD_ABORT);
        assertThat(InvalidAnnotationValueWithABeforeEachMethodAborting.TEST_METHOD_EXECUTIONS)
                .as("executions of the test method")
                .hasValue(0);
        assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(
                InvalidAnnotationValueWithABeforeEachMethodAborting.class);

    }

    // The extension aborting the test is registered after QuickPerf
    @QuickPerfTest
    @ExtendWith(MarkingAsQuickPerfJUnit5.class)
    @ExtendWith(ExtensionWithPairedCallbacks.class)
    @ExtendWith(AbortingTheTestInBeforeEach.class)
    static class QuickPerfJUnit5RegisteredWithABeforeEachCallbackAborting {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @Test
        void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    @Test
    void should_fail_a_test_registered_with_both_quickperf_extensions_whose_before_each_callback_aborts() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(QuickPerfJUnit5RegisteredWithABeforeEachCallbackAborting.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).as(errorReport).isOne();
        assertThat(result.getNumberOfAbortedTests()).as("aborted tests").isZero();
        assertThat(errorReport).containsOnlyOnce(BOTH_EXTENSIONS_REGISTERED)
                               .contains("Suppressed: " + BEFORE_EACH_CALLBACK_ABORT);
        assertThat(QuickPerfJUnit5RegisteredWithABeforeEachCallbackAborting.TEST_METHOD_EXECUTIONS)
                .as("executions of the test method")
                .hasValue(0);
        assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(
                QuickPerfJUnit5RegisteredWithABeforeEachCallbackAborting.class);

    }

    @QuickPerfTest
    @ExtendWith(ExtensionWithPairedCallbacks.class)
    static class QuickPerfRegisteredTwiceWithABeforeEachMethodAborting {

        @RegisterExtension
        static QuickPerfTestExtension quickPerfTestExtension = new QuickPerfTestExtension();

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @BeforeEach
        void abort_the_test() {
            Assumptions.assumeTrue(false, "a @BeforeEach method aborting the test");
        }

        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    @Test
    void should_fail_a_test_whose_before_each_method_aborts_once_with_quickperf_registered_twice() {

        // GIVEN
        Class<?> testClass = QuickPerfRegisteredTwiceWithABeforeEachMethodAborting.class;

        // WHEN
        JUnit5TestsResult result = JUnit5Tests.createInstance(testClass).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).as(errorReport).isOne();
        assertThat(result.getNumberOfAbortedTests()).as("aborted tests").isZero();
        assertThat(errorReport).containsOnlyOnce(INVALID_STACK_DEPTH)
                               .containsOnlyOnce("Suppressed: " + BEFORE_EACH_METHOD_ABORT);
        assertThat(QuickPerfRegisteredTwiceWithABeforeEachMethodAborting.TEST_METHOD_EXECUTIONS)
                .as("executions of the test method")
                .hasValue(0);
        assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(testClass);

    }

    @QuickPerfTest
    @ExtendWith(ExtensionWithPairedCallbacks.class)
    static class InvalidAnnotationValueWithABeforeEachMethodFailing {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @BeforeEach
        void fail_the_test() {
            throw new IllegalStateException("a @BeforeEach method failing the test");
        }

        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    // JUnit reports the first failure, with the next ones as suppressed exceptions
    @Test
    void should_report_the_invalid_annotation_value_of_a_test_whose_before_each_method_fails() {

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(InvalidAnnotationValueWithABeforeEachMethodFailing.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).as(errorReport).isOne();
        assertThat(errorReport).contains("=> " + BEFORE_EACH_METHOD_FAILURE)
                               .containsOnlyOnce("Suppressed: " + INVALID_STACK_DEPTH);
        assertThat(InvalidAnnotationValueWithABeforeEachMethodFailing.TEST_METHOD_EXECUTIONS)
                .as("executions of the test method")
                .hasValue(0);
        assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(
                InvalidAnnotationValueWithABeforeEachMethodFailing.class);

    }

    private static void assertThatTheCallbacksOfTheExtensionRegisteredAfterQuickPerfWerePaired(Class<?> testClass) {
        assertThat(ExtensionWithPairedCallbacks.CLASSES_WITH_AN_AFTER_EACH_WITHOUT_BEFORE_EACH)
                .as("Test classes whose extension registered after QuickPerf got afterEach without beforeEach")
                .doesNotContain(testClass.getName());
    }

}
