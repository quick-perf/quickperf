/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit4;

import org.junit.Test;
import org.junit.experimental.ParallelComputer;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.RunWith;
import org.junit.runner.notification.Failure;
import org.junit.runners.model.FrameworkMethod;
import org.junit.runners.model.InitializationError;
import org.junit.runners.model.Statement;
import org.quickperf.annotation.ExpectMaxExecutionTime;
import org.quickperf.jvm.annotations.ExpectNoHeapAllocation;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

public class QuickPerfJUnitRunnerTest {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ClassWithAMethodHavingFailingBusinessCode {

        @Test public void
        a_test_with_failing_business_code() {
            assertThat(false).isTrue();
        }

    }

    @Test public void
    a_test_with_failing_business_code_should_fail() {

        // GIVEN
        Class<?> testClass = ClassWithAMethodHavingFailingBusinessCode.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString()).contains(
                "expected:<[tru]e> but was:<[fals]e>");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ClassWithFunctionalAndPerfIssuesInDedicatedJvm {

        @ExpectNoHeapAllocation
        @Test public void
        failing_test() {
            throw new IllegalStateException("Functional issue !");
        }

    }

    @Test public void
    a_test_with_failing_business_code_and_a_performance_issue_in_a_dedicated_jvm() {

        // GIVEN
        Class<?> testClass = ClassWithFunctionalAndPerfIssuesInDedicatedJvm.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String report = printableResult.toString();

        assertThat(report).contains(
                "Performance-related and functional properties not respected");

        assertThat(report).contains("Functional issue !");

        String functionalIssueReportPart = report.split("Functional issue !")[1];
        // Does not contain org.quickperf stack trace:
        assertThat(functionalIssueReportPart).doesNotContain("org.quickperf");

    }

    // JUnit calls methodInvoker, withBefores and withAfters for each test method. When it executes the two test methods
    // in parallel, this runner makes each of them wait for the methodInvoker call of the other one before going on.
    public static class RunnerPreparingTwoTestsAtTheSameTime extends QuickPerfJUnitRunner {

        private final CyclicBarrier methodInvokerCalls = new CyclicBarrier(2);

        public RunnerPreparingTwoTestsAtTheSameTime(Class<?> testClass) throws InitializationError {
            super(testClass);
        }

        @Override
        public Statement methodInvoker(FrameworkMethod frameworkMethod, Object test) {
            Statement methodInvoker = super.methodInvoker(frameworkMethod, test);
            try {
                methodInvokerCalls.await(30, TimeUnit.SECONDS);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
            return methodInvoker;
        }

    }

    @RunWith(RunnerPreparingTwoTestsAtTheSameTime.class)
    public static class ClassWithTwoTestsHavingDifferentPerfIssues {

        @ExpectMaxExecutionTime(milliSeconds = 10)
        @Test public void
        test_expected_to_last_less_than_10_ms() throws InterruptedException {
            Thread.sleep(100);
        }

        @ExpectMaxExecutionTime(milliSeconds = 20)
        @Test public void
        test_expected_to_last_less_than_20_ms() throws InterruptedException {
            Thread.sleep(100);
        }

    }

    @Test public void
    tests_executed_in_parallel_should_be_evaluated_with_their_own_annotations() {

        // GIVEN
        Class<?> testClass = ClassWithTwoTestsHavingDifferentPerfIssues.class;

        // WHEN
        Result result = JUnitCore.runClasses(new ParallelComputer(false, true), testClass);

        // THEN
        assertThat(result.getFailureCount()).isEqualTo(2);

        assertThat(failureMessageOf("test_expected_to_last_less_than_10_ms", result))
                .contains("expected to be less than <10 ms>");

        assertThat(failureMessageOf("test_expected_to_last_less_than_20_ms", result))
                .contains("expected to be less than <20 ms>");

    }

    private static String failureMessageOf(String testMethodName, Result result) {
        for (Failure failure : result.getFailures()) {
            if (testMethodName.equals(failure.getDescription().getMethodName())) {
                return failure.getMessage();
            }
        }
        throw new AssertionError(testMethodName + " did not fail");
    }

}
