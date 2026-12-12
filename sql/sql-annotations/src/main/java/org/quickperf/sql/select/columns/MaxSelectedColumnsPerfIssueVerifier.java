/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.columns;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectMaxSelectedColumn;
import org.quickperf.unit.Count;

public class MaxSelectedColumnsPerfIssueVerifier implements VerifiablePerformanceIssue<ExpectMaxSelectedColumn, Count> {

    public static final MaxSelectedColumnsPerfIssueVerifier INSTANCE = new MaxSelectedColumnsPerfIssueVerifier();

    private MaxSelectedColumnsPerfIssueVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectMaxSelectedColumn annotation, Count maxSqlCountMeasure) {

        Count expectedCount = new Count(annotation.value());

        if(maxSqlCountMeasure.isGreaterThan(expectedCount)) {
            return buildPerfIssue(maxSqlCountMeasure, expectedCount);
        }

        return PerfIssue.NONE;

    }

    private PerfIssue buildPerfIssue(Count maxSqlCountMeasure, Count expectedCount) {
        String description =
                    "Maximum expected number of selected columns "
                  + "<" + expectedCount.getValue() + ">"
                  + " but is "
                  + "<" + maxSqlCountMeasure.getValue() + ">" + "."
                  + maxSqlCountMeasure.getComment();
        return new PerfIssue(description);
    }

}
