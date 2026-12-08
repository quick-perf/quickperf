/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.sql.annotation.DisplaySql;
import org.quickperf.sql.annotation.ProfileConnection;
import org.quickperf.sql.display.DisplaySqlRecorder;

import java.lang.annotation.Annotation;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class InvalidAnnotationValueTest {

    // The stack depth is checked only when the stack trace is displayed. The recorder of @DisplaySql, declared first, is
    // built first: it registers itself when it is built.
    @QuickPerfUnderTest
    static class DisplaySqlAndAnInvalidStackDepth {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @DisplaySql
        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        public void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    @Test
    public void should_fail_a_test_with_an_invalid_annotation_value_and_release_the_recorders_already_built()
            throws NoSuchMethodException {

        // GIVEN: QuickPerf builds the recorders in the order of the annotations, the recorder of @DisplaySql first. If
        // it were built after the failure, it could never be left registered, and the test would always pass.
        Annotation[] annotations = DisplaySqlAndAnInvalidStackDepth.class.getMethod("a_test").getAnnotations();
        assertThat(annotations[0]).as("first annotation of the test method").isInstanceOf(DisplaySql.class);
        int testMethodExecutionsBefore = DisplaySqlAndAnInvalidStackDepth.TEST_METHOD_EXECUTIONS.get();

        // WHEN: on this thread, as the test
        JUnit5TestsResult result = JUnit5Tests.createInstance(DisplaySqlAndAnInvalidStackDepth.class).run();

        // THEN
        assertThat(result.getNumberOfFailures()).isOne();
        assertThat(result.getErrorReport()).contains("IllegalArgumentException")
                                           .contains("The stackDepth of @ProfileConnection should be a positive value");
        assertThat(DisplaySqlAndAnInvalidStackDepth.TEST_METHOD_EXECUTIONS.get() - testMethodExecutionsBefore)
                .as("executions of the test method")
                .isZero();
        assertThat(SqlRecorderRegistry.INSTANCE.getSqlRecorderOfType(DisplaySqlRecorder.class))
                .as("recorder of @DisplaySql left registered on the thread of the test")
                .isNull();

    }

    // Records its callbacks. An extension can release in afterEach what it sets up in beforeEach: it needs both.
    static class ExtensionRegisteredAfterQuickPerf implements BeforeEachCallback, AfterEachCallback {

        static final AtomicInteger BEFORE_EACH_CALLS = new AtomicInteger();

        static final AtomicInteger AFTER_EACH_CALLS = new AtomicInteger();

        @Override
        public void beforeEach(ExtensionContext context) {
            BEFORE_EACH_CALLS.incrementAndGet();
        }

        @Override
        public void afterEach(ExtensionContext context) {
            AFTER_EACH_CALLS.incrementAndGet();
        }

    }

    @QuickPerfUnderTest
    @ExtendWith(ExtensionRegisteredAfterQuickPerf.class)
    static class InvalidStackDepthWithAnExtensionRegisteredAfterQuickPerf {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        public void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    @Test
    public void should_fail_an_invalid_annotation_value_after_the_before_each_callback_of_the_next_extension() {

        // GIVEN
        int beforeEachCallsBefore = ExtensionRegisteredAfterQuickPerf.BEFORE_EACH_CALLS.get();
        int afterEachCallsBefore = ExtensionRegisteredAfterQuickPerf.AFTER_EACH_CALLS.get();
        int testMethodExecutionsBefore =
                InvalidStackDepthWithAnExtensionRegisteredAfterQuickPerf.TEST_METHOD_EXECUTIONS.get();

        // WHEN
        JUnit5TestsResult result =
                JUnit5Tests.createInstance(InvalidStackDepthWithAnExtensionRegisteredAfterQuickPerf.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).as(errorReport).isOne();
        assertThat(errorReport).contains("IllegalArgumentException")
                               .contains("The stackDepth of @ProfileConnection should be a positive value");
        assertThat(InvalidStackDepthWithAnExtensionRegisteredAfterQuickPerf.TEST_METHOD_EXECUTIONS.get()
                   - testMethodExecutionsBefore)
                .as("executions of the test method")
                .isZero();
        // QuickPerf fails the test after the beforeEach callbacks of the extensions registered after it
        assertThat(ExtensionRegisteredAfterQuickPerf.BEFORE_EACH_CALLS.get() - beforeEachCallsBefore)
                .as("beforeEach calls of the extension registered after QuickPerf")
                .isOne();
        assertThat(ExtensionRegisteredAfterQuickPerf.AFTER_EACH_CALLS.get() - afterEachCallsBefore)
                .as("afterEach calls of the extension registered after QuickPerf")
                .isOne();

    }

    @QuickPerfUnderTest
    static class InvalidStackDepthWithABeforeEachMethodAborting {

        static final AtomicInteger TEST_METHOD_EXECUTIONS = new AtomicInteger();

        @BeforeEach
        void abort_the_test() {
            assumeTrue(false, "a @BeforeEach method aborting the test");
        }

        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        public void a_test() {
            TEST_METHOD_EXECUTIONS.incrementAndGet();
        }

    }

    // JUnit calls no beforeTestExecution callback after an abort in a @BeforeEach method: QuickPerf then fails the
    // test in afterEach. Otherwise, the test would be reported as skipped.
    @Test
    public void should_fail_an_invalid_annotation_value_of_a_test_whose_before_each_method_aborts() {

        // GIVEN
        int testMethodExecutionsBefore = InvalidStackDepthWithABeforeEachMethodAborting.TEST_METHOD_EXECUTIONS.get();

        // WHEN
        JUnit5TestsResult result = JUnit5Tests.createInstance(InvalidStackDepthWithABeforeEachMethodAborting.class).run();

        // THEN
        String errorReport = result.getErrorReport();
        assertThat(result.getNumberOfFailures()).as(errorReport).isOne();
        assertThat(result.getNumberOfAbortedTests()).as("aborted tests").isZero();
        assertThat(errorReport).contains("The stackDepth of @ProfileConnection should be a positive value");
        assertThat(InvalidStackDepthWithABeforeEachMethodAborting.TEST_METHOD_EXECUTIONS.get()
                   - testMethodExecutionsBefore)
                .as("executions of the test method")
                .isZero();

    }

}
