/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.update.columns;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectMaxUpdatedColumn;
import org.quickperf.unit.Count;

public class MaxUpdatedColumnsPerfIssueVerifier implements VerifiablePerformanceIssue<ExpectMaxUpdatedColumn, Count> {

    public static final MaxUpdatedColumnsPerfIssueVerifier INSTANCE = new MaxUpdatedColumnsPerfIssueVerifier();

    private MaxUpdatedColumnsPerfIssueVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectMaxUpdatedColumn annotation, Count maxSqlCountMeasure) {

        Count expectedCount = new Count(annotation.value());

        if(maxSqlCountMeasure.isGreaterThan(expectedCount)) {
            return buildPerfIssue(maxSqlCountMeasure, expectedCount);
        }

        return PerfIssue.NONE;

    }

    private PerfIssue buildPerfIssue(Count maxSqlCountMeasure, Count expectedCount) {
        String description =
                    "Maximum expected number of updated columns "
                  + "<" + expectedCount.getValue() + ">"
                  + " but is "
                  + "<" + maxSqlCountMeasure.getValue() + ">" + "."
                  + System.lineSeparator()
                  + System.lineSeparator()
                  + "The following requests were executed: "
                  + System.lineSeparator()
                  + maxSqlCountMeasure.getComment();
        return new PerfIssue(description);
    }

}
