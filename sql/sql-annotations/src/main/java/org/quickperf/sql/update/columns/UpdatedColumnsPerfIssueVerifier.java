/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.update.columns;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectUpdatedColumn;

public class UpdatedColumnsPerfIssueVerifier implements VerifiablePerformanceIssue<ExpectUpdatedColumn, NumberOfUpdatedColumnsStatisticsMeasure> {

    public static final UpdatedColumnsPerfIssueVerifier INSTANCE = new UpdatedColumnsPerfIssueVerifier();

    private UpdatedColumnsPerfIssueVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectUpdatedColumn annotation, NumberOfUpdatedColumnsStatisticsMeasure measure) {

        NumberOfUpdatedColumnsStatistics updatedColumnsStatistics = measure.getValue();

        int expectedUpdatesColumns = annotation.value();

        long maxColumnCount = updatedColumnsStatistics.getMax();
        long minColumnCount = updatedColumnsStatistics.getMin();

        if(  expectedUpdatesColumns != minColumnCount || expectedUpdatesColumns != maxColumnCount
          ) {
            return buildPerfIssue(expectedUpdatesColumns, maxColumnCount, minColumnCount);
        }

        return PerfIssue.NONE;

    }

    private PerfIssue buildPerfIssue(int expectedUpdatesColumns, long maxColumnCount, long minColumnCount) {

        String assertionMessage = "Expected number of updated columns "
                                + "<" + expectedUpdatesColumns + ">";

        boolean oneColumnUpdated = minColumnCount == maxColumnCount;
        if(oneColumnUpdated) {
            assertionMessage += " but is " + "<" + minColumnCount + ">" + ".";
        } else {
            assertionMessage += " but is between " + "<" + minColumnCount + ">"
                              + " and " + "<" + maxColumnCount +  ">.";
        }

        return new PerfIssue(assertionMessage);

    }

}