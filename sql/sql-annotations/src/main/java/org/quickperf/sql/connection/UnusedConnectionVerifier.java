/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectAllConnectionsUsed;
import org.quickperf.sql.framework.ClassPath;

public class UnusedConnectionVerifier implements VerifiablePerformanceIssue<ExpectAllConnectionsUsed, UnusedConnection> {

    public static final UnusedConnectionVerifier INSTANCE = new UnusedConnectionVerifier();

    private UnusedConnectionVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(ExpectAllConnectionsUsed annotation, UnusedConnection unusedConnection) {
        if (unusedConnection == UnusedConnection.NONE) {
            return PerfIssue.NONE;
        }
        String description = "Database connection obtained but not used";
        if (unusedConnection == UnusedConnection.OF_A_TRANSACTION && ClassPath.INSTANCE.containsSpringTx()) {
            String lightBulb = "\uD83D\uDCA1";
            description += System.lineSeparator()
                    + lightBulb + " If Spring manages the transaction, it obtains the connection when the transaction"
                    + " begins, even if no SQL statement is executed";
        }
        return new PerfIssue(description);
    }

}
