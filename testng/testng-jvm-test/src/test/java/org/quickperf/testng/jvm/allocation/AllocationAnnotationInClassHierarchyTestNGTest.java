/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.jvm.allocation;

import org.quickperf.testng.TestNGTests;
import org.quickperf.testng.TestNGTests.TestNGTestsResult;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AllocationAnnotationInClassHierarchyTestNGTest {

    @Test public void
    concrete_class_inheriting_allocation_annotation_should_measure_allocation() {

        // GIVEN
        Class<?> testClass = TestNGConcreteClassExtendingAbstract.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport).hasMessageContaining(
                "Expected heap allocation (test method thread) to be less than 439 bytes but is 440 bytes");

    }

}
