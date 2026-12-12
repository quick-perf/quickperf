/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.quickperf.spring.springboottest.testng.DetectionOfNPlusOneSelectInServiceWithExpectSelect;
import org.quickperf.spring.springboottest.testng.DetectionOfNPlusOneSelectWithMockMvc;
import org.quickperf.testng.TestNGTests;
import org.quickperf.testng.TestNGTests.TestNGTestsResult;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

// QuickPerfSqlTestNGListener with Spring Boot 4. TestNG executes the test classes of the testng package
public class SpringBootTestNGTest {

    @Test
    public void should_fail_if_select_number_is_greater_than_expected_from_spring_service() {

        // GIVEN
        Class<?> testClass = DetectionOfNPlusOneSelectInServiceWithExpectSelect.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport)
                      .hasMessageContaining("You may think that <1> select statement was sent to the database")
                      .hasMessageContaining("Perhaps you are facing an N+1 select issue")
                      .hasMessageContaining("With Hibernate, you may fix it by")
                      .hasMessageContaining("With Spring Data JPA, you may fix it by");

    }

    @Test
    public void should_fail_if_select_number_is_greater_than_expected_with_mock_mvc() {

        // GIVEN
        Class<?> testClass = DetectionOfNPlusOneSelectWithMockMvc.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport)
                      .hasMessageContaining("You may think that <1> select statement was sent to the database")
                      .hasMessageContaining("Perhaps you are facing an N+1 select issue");

    }

}
