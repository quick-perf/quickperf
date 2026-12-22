/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.sql;

import org.quickperf.testng.TestNGTests;
import org.testng.ITestResult;
import org.testng.annotations.Test;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

public class QuickPerfSqlTestNGListenerTest {

    @Test public void
    a_test_with_failing_business_code_should_fail() {

        // GIVEN
        Class<?> testClass = TestNGMethodFailingWithQuickPerfSqlTestNGListener.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTests.TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport).hasMessageContaining("expected [false] but found [true]");

    }

    @Test public void
    a_test_should_fail_if_the_number_of_sql_statements_is_not_as_expected() {

        // GIVEN
        Class<?> testClass = SqlSelectWithQuickPerfSqlTestNGListener.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTests.TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport).hasMessageContaining("a performance-related property is not respected")
                               .hasMessageContaining("You may think that <5> select statements were sent to the database")
                               .hasMessageContaining("But there is in fact <1>...");

    }


    @Test public void
    disable_quick_perf_annotation_should_disable_quick_perf_features() {

        // GIVEN
        Class<?> testClass = QuickPerfSqlTestNGListenerAndDisableQuickPerf.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTests.TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfPassedTest()).isOne();

    }

    @Test public void
    quickperf_should_report_issues_on_performance_and_functional_properties() {


        // GIVEN
        Class<?> testClass = QuickPerfSqlTestNGListenerAndFailingBusinessBehaviorAndSelectNumberIssue.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTests.TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isOne();

        Throwable errorReport = testsResult.getThrowableOfFirstTest();
        assertThat(errorReport)
                .hasMessageContaining("Performance-related and functional properties not respected");

    }

    @Test public void
    should_report_the_failure_of_a_configuration_method_and_the_issue_found_during_its_execution() {

        // GIVEN
        Class<?> testClass = LatePerfIssueInAFailingConfigurationMethod.class;
        TestNGTests testNGTests = TestNGTests.createInstance(testClass);

        // WHEN
        TestNGTests.TestNGTestsResult testsResult = testNGTests.run();

        // THEN
        List<ITestResult> configurationFailures = testsResult.getConfigurationFailures();
        assertThat(configurationFailures).hasSize(1);

        Throwable configurationThrowable = configurationFailures.get(0).getThrowable();
        assertThat(configurationThrowable).hasMessage("failure of the configuration method");
        assertThat(configurationThrowable.getSuppressed()).hasSize(1);
        assertThat(configurationThrowable.getSuppressed()[0]).hasMessageContaining("[PERF] late performance issue");

    }

    // QuickPerf marks the threads executing the code of a test class as test
    // threads, even if QuickPerf is disabled for the test: their SQL is
    // recorded for their own test only, and not for the tests recording at
    // the same time.
    @Test public void
    should_mark_the_thread_executing_the_code_of_a_test_class() throws Exception {

        // GIVEN
        final TestNGTests testNGTests = TestNGTests.createInstance(TestNGCodeWithQuickPerfSqlTestNGListener.class);

        // WHEN: on a thread that executed no test yet
        ExecutorService newThread = Executors.newSingleThreadExecutor();
        TestNGTests.TestNGTestsResult testsResult;
        try {
            testsResult = newThread.submit(new Callable<TestNGTests.TestNGTestsResult>() {
                @Override
                public TestNGTests.TestNGTestsResult call() {
                    return testNGTests.run();
                }
            }).get(60, TimeUnit.SECONDS);
        } finally {
            newThread.shutdownNow();
        }

        // THEN
        assertThat(testsResult.getNumberOfFailedTest()).isZero();
        assertThat(testsResult.getNumberOfPassedTest()).isEqualTo(2);

    }

}
