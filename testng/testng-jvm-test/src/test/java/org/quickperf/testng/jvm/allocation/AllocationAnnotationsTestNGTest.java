/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.jvm.allocation;

import org.quickperf.testng.TestNGTests;
import org.quickperf.testng.TestNGTests.TestNGTestsResult;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AllocationAnnotationsTestNGTest {

    @Test public void
    test_should_fail_if_allocation_is_greater_than_expected() {

        // GIVEN
        Class<?> testClass = TestNGClassWithMethodAnnotatedWithExpectMaxHeapAllocation.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport).hasMessageContaining(
                "Expected heap allocation (test method thread) to be less than 439 bytes but is 440 bytes");

    }

    @Test
    public void test_should_fail_if_test_method_annotated_with_no_allocation_allocates() {

        // GIVEN
        Class<?> testClass = TestNGClassWithAMethodAllocatingAndAnnotatedWithExpectNoHeapAllocation.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        assertThat(testsResult.getThrowableOfFirstTest()).hasMessageContaining(
                "Expected no heap allocation (test method thread) but is 440 bytes.");

    }

    @Test
    public void test_should_not_fail_with_a_method_without_allocation_and_annotated_with_no_allocation() {

        // GIVEN
        Class<?> testClass = TestNGClassWithAMethodNotAllocatingAndAnnotatedWithExpectNoHeapAllocation.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfPassedTest()).isOne();

    }

}
