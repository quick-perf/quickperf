/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

import java.util.Collection;

public class PerfIssuesToFormat {

    private final Collection<PerfIssue> perfIssues;

    private final PerfIssuesFormat perfIssuesFormat;

    public PerfIssuesToFormat(Collection<PerfIssue> perfIssues, PerfIssuesFormat perfIssuesFormat) {
        this.perfIssues = perfIssues;
        this.perfIssuesFormat = perfIssuesFormat;
    }

    public String format() {
        return perfIssuesFormat.format(perfIssues);
    }

    public int getNumberOfPerfIssues() {
        return perfIssues.size();
    }

}
