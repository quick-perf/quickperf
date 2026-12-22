/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.sql;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.PerfIssuesFormat;
import org.quickperf.issue.PerfIssuesToFormat;
import org.quickperf.reporter.LatePerfIssueReporter;
import org.quickperf.testng.QuickPerfSqlTestNGListener;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.Collections;

@Listeners({QuickPerfSqlTestNGListener.class})
public class LatePerfIssueInAFailingConfigurationMethod {

    @Test
    public void test() { }

    @AfterMethod
    public void report_an_issue_and_fail() {
        PerfIssue perfIssue = new PerfIssue("late performance issue");
        PerfIssuesToFormat perfIssuesToFormat
                = new PerfIssuesToFormat(Collections.singletonList(perfIssue), PerfIssuesFormat.STANDARD);
        LatePerfIssueReporter.INSTANCE.report(Collections.singletonList(perfIssuesToFormat));
        throw new IllegalStateException("failure of the configuration method");
    }

}
