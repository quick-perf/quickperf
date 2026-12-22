/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

// JUnit registers the instance of a @RegisterExtension field even if @QuickPerfUnderTest has registered the extension.
// Only one instance measures a test: the other one would take the performance issue for a failure of the test method, and
// report it again.
class QuickPerfRegisteredTwiceTest {

    @QuickPerfUnderTest
    static class NoSelectExecuted {

        @RegisterExtension
        static final QuickPerfExtensionForwarder SECOND_INSTANCE = new QuickPerfExtensionForwarder();

        @ExpectSelect(1)
        @Test
        void a_test() { }

    }

    @Test
    void should_report_the_performance_issue_of_a_test_once() {
        assertThatThePerformanceIssueIsReportedOnce(NoSelectExecuted.class);
    }

    @QuickPerfUnderTest
    static class NoSelectExecutedByARepeatedTest {

        @RegisterExtension
        static final QuickPerfExtensionForwarder SECOND_INSTANCE = new QuickPerfExtensionForwarder();

        @ExpectSelect(1)
        @RepeatedTest(1)
        void a_repeated_test() { }

    }

    @Test
    void should_report_the_performance_issue_of_a_repeated_test_once() {
        assertThatThePerformanceIssueIsReportedOnce(NoSelectExecutedByARepeatedTest.class);
    }

    private static void assertThatThePerformanceIssueIsReportedOnce(Class<?> testClass) {
        JUnit5TestsResult result = JUnit5Tests.createInstance(testClass).run();
        assertThat(result.getNumberOfFailures()).isOne();
        assertThat(result.getErrorReport()).contains("a performance-related property is not respected")
                                           .doesNotContain("Performance-related and functional properties not respected");
    }

}
