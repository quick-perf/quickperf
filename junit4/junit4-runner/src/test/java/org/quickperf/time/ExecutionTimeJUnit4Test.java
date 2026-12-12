/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.annotation.ExpectMaxExecutionTime;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

public class ExecutionTimeJUnit4Test {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ClassWithTestHavingAnExecutionTimeGreaterThanExpected {

        @ExpectMaxExecutionTime(milliSeconds = 100)
        @Test
        public void test_during_about_one_second() throws InterruptedException {
            Thread.sleep(1_000L);
        }

    }

    @Test public void
    should_fail_if_execution_time_is_greater_than_expected() {

        // GIVEN
        Class<?> testClass = ClassWithTestHavingAnExecutionTimeGreaterThanExpected.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("Execution time of the test method expected to be less than <100 ms> but is <");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ClassWithTestHavingAnExecutionTimeLessThanExpected {

        @ExpectMaxExecutionTime(seconds = 1)
        @Test
        public void test_during_about_one_second() throws InterruptedException {
            Thread.sleep(10);
        }

    }

    @Test public void
    should_succeed_if_execution_time_is_less_than_expected() {

        // GIVEN
        Class<?> testClass = ClassWithTestHavingAnExecutionTimeLessThanExpected.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ClassWithTestHavingAnExecutionTimeGreaterThanExpectedInASpecificJVM {

        @ExpectMaxExecutionTime(milliSeconds = 100)
        @HeapSize(value = 10, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void test_during_about_one_second() throws InterruptedException {
            Thread.sleep(1_000L);
        }

    }

    @Test public void
    should_fail_if_execution_time_is_greater_than_expected_in_a_specific_jvm() {

        // GIVEN
        Class<?> testClass = ClassWithTestHavingAnExecutionTimeGreaterThanExpectedInASpecificJVM.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("Execution time of the test method expected to be less than <100 ms> but is <");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ClassWithTestHavingAnExecutionTimeLessThanExpectedInASpecificJVM {

        @ExpectMaxExecutionTime(seconds = 1)
        @HeapSize(value = 10, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void test_during_about_one_second() throws InterruptedException {
            Thread.sleep(10);
        }

    }

    @Test public void
    should_succeed_if_execution_time_is_less_than_expected_in_a_specific_jvm() {

        // GIVEN
        Class<?> testClass = ClassWithTestHavingAnExecutionTimeLessThanExpectedInASpecificJVM.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isZero();

    }

}
