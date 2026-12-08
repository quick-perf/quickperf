/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.jvm.annotations.MeasureHeapAllocation;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JUnit5ExtensionTest {

    @QuickPerfTest
    public static class JUnit5MethodFailing {

        @Test
        public void a_failing_test() {
            assertThat(false).isTrue();
        }

    }

    @Test public void
    a_test_with_failing_business_code_should_fail() {

        // GIVEN
        Class<JUnit5MethodFailing> testClass = JUnit5MethodFailing.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("Expecting:")
                               .contains("<false>")
                               .contains("to be equal to:")
                               .contains("<true>");

    }

    @QuickPerfTest
    public static class JUnit5MethodFailingInASpecificJvm {

        @HeapSize(value = 10, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void a_failing_test() {
            assertThat(false).isTrue();
        }

    }

    @Test public void
    a_test_with_failing_business_code_should_fail_when_the_test_method_is_executed_in_a_specific_jvm() {

        // GIVEN
        Class<?> testClass = JUnit5MethodFailingInASpecificJvm.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("Expecting:")
                               .contains("<false>")
                               .contains("to be equal to:")
                               .contains("<true>");

    }

    @QuickPerfTest
    public static class TestWithBeforeEachAndAfterEach {
        @BeforeEach
        void createLockFile() throws IOException {
            File file = new File("lock");
            if(!file.createNewFile()){
                throw new RuntimeException("Unable to create lock file");
            }
        }

        // this test will fork the VM so if we didn't skip the BeforeEach/AfterEach invocation
        // the file will be created twice
        @Test
        @MeasureHeapAllocation
        void checkLockFile() {
            File file = new File("lock");
            assertTrue(file.exists());
        }

        @AfterEach
        void deleteLockFile() {
            File file = new File("lock");
            if(!file.delete()){
                throw new RuntimeException("Unable to delete lock file");
            }
        }
    }

    @Test public void
    a_test_with_before_each_and_after_each_must_work_on_forked_vm() {
        // GIVEN
        Class<?> testClass = TestWithBeforeEachAndAfterEach.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();

        String errorReport = jUnit5TestsResult.getErrorReport();
        System.err.println(errorReport);
        assertThat(errorReport).isNullOrEmpty();
    }

    // The autodetection of extensions, enabled for the tests of this module, would register QuickPerf first
    private static final Map<String, String> AUTODETECTION_DISABLED =
            Collections.singletonMap("junit.jupiter.extensions.autodetection.enabled", "false");

    // Executes the test method itself and skips the invocation
    public static class ExecutingTheTestMethodItself implements InvocationInterceptor {

        @Override
        public void interceptTestMethod(Invocation<Void> invocation
                                      , ReflectiveInvocationContext<Method> invocationContext
                                      , ExtensionContext extensionContext) throws Throwable {
            Method testMethod = invocationContext.getExecutable();
            testMethod.setAccessible(true);
            try {
                testMethod.invoke(invocationContext.getTarget().get(), invocationContext.getArguments().toArray());
            } catch (InvocationTargetException e) {
                throw e.getTargetException();
            } finally {
                invocation.skip();
            }
        }

    }

    @ExtendWith(ExecutingTheTestMethodItself.class)
    @QuickPerfTest
    public static class TestNeedingASpecificJvmExecutedByAnExtensionRegisteredBeforeQuickPerf {

        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void a_test() { }

    }

    @Test public void
    should_fail_a_test_needing_a_specific_jvm_whose_method_was_not_executed_through_quickperf() {

        // GIVEN
        Class<?> testClass = TestNeedingASpecificJvmExecutedByAnExtensionRegisteredBeforeQuickPerf.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass, AUTODETECTION_DISABLED);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN: QuickPerf started no JVM for the test
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("The QuickPerf JUnit 5 extension (quick-perf-junit5) did not execute the test"
                                       + " method, so it checked no performance property")
                               .contains("Register QuickPerf first");

    }

    @QuickPerfTest
    public static class TestExecutedInASpecificJvm {

        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void a_test() { }

    }

    @Test public void
    should_not_fail_a_test_executed_in_a_specific_jvm() {

        // GIVEN
        Class<?> testClass = TestExecutedInASpecificJvm.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass, AUTODETECTION_DISABLED);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN: the specific JVM executed the test method, which this JVM skipped
        assertThat(jUnit5TestsResult.getNumberOfFailures()).as(jUnit5TestsResult.getErrorReport()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();

    }

    // No global annotation in this module: no annotation applies to the test
    @ExtendWith(ExecutingTheTestMethodItself.class)
    @QuickPerfTest
    public static class TestWithoutAnnotationExecutedByAnExtensionRegisteredBeforeQuickPerf {

        @Test
        public void a_test() { }

    }

    @Test public void
    should_not_fail_a_test_without_annotation_whose_method_was_not_executed_through_quickperf() {

        // GIVEN
        Class<?> testClass = TestWithoutAnnotationExecutedByAnExtensionRegisteredBeforeQuickPerf.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass, AUTODETECTION_DISABLED);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN: no performance property could go unchecked
        assertThat(jUnit5TestsResult.getNumberOfFailures()).as(jUnit5TestsResult.getErrorReport()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();

    }

}
