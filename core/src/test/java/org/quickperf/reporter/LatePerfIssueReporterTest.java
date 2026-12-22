/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.reporter;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.Test;
import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.PerfIssuesFormat;
import org.quickperf.issue.PerfIssuesToFormat;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class LatePerfIssueReporterTest {

    private final LatePerfIssueReporter reporter = LatePerfIssueReporter.INSTANCE;

    @Test public void
    should_throw_the_issue_unless_the_test_framework_adapter_collects_it() {

        assertThatReportThrowsTheIssue();

        reporter.startCollecting();
        reportAnIssue();
        AssertionError collectedIssue = reporter.stopCollecting();
        assertThat(collectedIssue).hasMessageContaining("[PERF] late performance issue");

        assertThatReportThrowsTheIssue();

    }

    private void assertThatReportThrowsTheIssue() {
        assertThatThrownBy(new ThrowingCallable() {
            @Override
            public void call() {
                reportAnIssue();
            }
        })
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("[PERF] late performance issue");
    }

    private void reportAnIssue() {
        PerfIssue perfIssue = new PerfIssue("late performance issue");
        PerfIssuesToFormat perfIssuesToFormat
                = new PerfIssuesToFormat(Collections.singletonList(perfIssue), PerfIssuesFormat.STANDARD);
        reporter.report(Collections.singletonList(perfIssuesToFormat));
    }

}
