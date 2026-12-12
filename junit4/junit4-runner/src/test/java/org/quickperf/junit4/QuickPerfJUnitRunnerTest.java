/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit4;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.jvm.annotations.ExpectNoHeapAllocation;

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

}
