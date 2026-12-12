/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.testngspringboottest;

import org.quickperf.spring.testngspringboottest.service.DetectionOfNPlusOneSelectInServiceWithExpectSelect;
import org.quickperf.testng.TestNGTests;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBootExpectSelectTestNGTest {

    @Test
    public void should_fail_if_select_number_is_greater_than_expected_from_spring_service() {

        // GIVEN
        Class<?> testClass = DetectionOfNPlusOneSelectInServiceWithExpectSelect.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTests.TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport)
                      .hasMessageContaining("You may think that <1> select statement was sent to the database")
                      .hasMessageContaining("Perhaps you are facing an N+1 select issue")
                      .hasMessageContaining("With Hibernate, you may fix it by")
                      .hasMessageContaining("With Spring Data JPA, you may fix it by");

    }

}
