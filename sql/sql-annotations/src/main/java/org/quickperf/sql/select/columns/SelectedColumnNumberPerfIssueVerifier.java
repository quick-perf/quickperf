/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.columns;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectSelectedColumn;
import org.quickperf.unit.Count;

public class SelectedColumnNumberPerfIssueVerifier implements VerifiablePerformanceIssue<ExpectSelectedColumn, Count> {

    public static final SelectedColumnNumberPerfIssueVerifier INSTANCE = new SelectedColumnNumberPerfIssueVerifier();

    private SelectedColumnNumberPerfIssueVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectSelectedColumn annotation, Count measuredCount) {

        Count expectedCount = new Count(annotation.value());

        if (!measuredCount.isEqualTo(expectedCount)) {
            return buildPerfIssue(measuredCount, expectedCount);
        }

        return PerfIssue.NONE;

    }

    private PerfIssue buildPerfIssue(Count measuredCount, Count expectedCount) {

        String description = "You may think that <" + expectedCount.getValue() + "> column"
                + (expectedCount.getValue() > 1 ? "s were" : " was" )
                + " selected"
                + System.lineSeparator()
                + "       " + "But in fact <" + measuredCount.getValue() + ">..."
                ;

        return new PerfIssue(description);

    }

}
