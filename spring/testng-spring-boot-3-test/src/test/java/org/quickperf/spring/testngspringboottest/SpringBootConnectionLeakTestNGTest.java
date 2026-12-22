/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.testngspringboottest;

import org.quickperf.spring.testngspringboottest.connectionleak.ConnectionLeaksOfTheSecondDataSource;
import org.quickperf.testng.TestNGTests;
import org.quickperf.testng.TestNGTests.TestNGTestsResult;
import org.testng.ITestResult;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBootConnectionLeakTestNGTest {

    @Test
    public void should_report_only_the_connection_never_closed() {

        // GIVEN
        Class<?> testClass = ConnectionLeaksOfTheSecondDataSource.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        // TestNG has already published the result of the test when Spring ends the transaction in an @AfterMethod
        assertThat(testsResult.getNumberOfPassedTest()).isEqualTo(3);
        assertThat(testsResult.getNumberOfFailedTest()).isZero();
        assertThat(testsResult.getNumberOfSkippedTests()).isZero();

        List<ITestResult> configurationFailures = testsResult.getConfigurationFailures();
        assertThat(configurationFailures).hasSize(1);
        assertThat(configurationFailures.get(0).getThrowable())
                .hasMessageContaining("[PERF] Database connection leak");

    }

}
