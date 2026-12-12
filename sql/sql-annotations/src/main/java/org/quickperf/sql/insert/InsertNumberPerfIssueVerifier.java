/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.insert;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectInsert;
import org.quickperf.unit.Count;

import static org.quickperf.sql.SqlStatementPerfIssueBuilder.aSqlPerfIssue;

public class InsertNumberPerfIssueVerifier implements VerifiablePerformanceIssue<ExpectInsert, Count> {

    public static final InsertNumberPerfIssueVerifier INSTANCE = new InsertNumberPerfIssueVerifier();

    private InsertNumberPerfIssueVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectInsert annotation, Count measuredCount) {

        Count expectedCount = new Count(annotation.value());

        if (!measuredCount.isEqualTo(expectedCount)) {
            return aSqlPerfIssue().buildNotEqualNumberOfStatements(measuredCount
                                                                 , expectedCount
                                                                 , "INSERT");
        }

        return PerfIssue.NONE;

    }

}
