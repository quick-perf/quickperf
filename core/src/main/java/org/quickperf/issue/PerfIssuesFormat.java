/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

import java.util.Collection;

public interface PerfIssuesFormat {

    PerfIssuesFormat STANDARD = new PerfIssuesFormat() {

        @Override
        public String format(Collection<PerfIssue> perfIssues) {
            StringBuilder sb = new StringBuilder();
            int perfIssueCount = 0;
            for (PerfIssue perfIssue : perfIssues) {
                if (perfIssueCount != 0) {
                    sb.append(System.lineSeparator());
                    sb.append(System.lineSeparator());
                }
                perfIssueCount++;
                sb.append("[PERF] " + perfIssue.getDescription());
            }
            return sb.toString();
        }

    };

    String format(Collection<PerfIssue> perfIssues);

}
