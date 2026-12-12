/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.delete;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectMaxDelete;
import org.quickperf.unit.Count;

import static org.quickperf.sql.SqlStatementPerfIssueBuilder.aSqlPerfIssue;

public class MaxOfDeletesPerfIssueVerifier implements VerifiablePerformanceIssue<ExpectMaxDelete, Count> {
	
    public static final MaxOfDeletesPerfIssueVerifier INSTANCE = new MaxOfDeletesPerfIssueVerifier();

    private MaxOfDeletesPerfIssueVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectMaxDelete annotation, Count measuredCount) {

        Count expectedCount = new Count(annotation.value());

        if(measuredCount.isGreaterThan(expectedCount)) {
            return buildPerfIssue(measuredCount, expectedCount);
        }

        return PerfIssue.NONE;

    }

    private PerfIssue buildPerfIssue(Count measuredCount, Count expectedCount) {

        String description = aSqlPerfIssue().buildMaxOfStatementsDesc(measuredCount
                                                                    , expectedCount
                                                                    , "delete");

        return new PerfIssue(description);

    }

}
