/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.PerfIssuesFormat;
import org.quickperf.issue.PerfIssuesToFormat;
import org.quickperf.reporter.LatePerfIssueReporter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The connection leak checks waiting for the end of the transaction that the test framework manages for the test.
 * <p>
 * A transaction can keep a connection open until it ends. When the test framework ends the transaction after the test
 * method, a connection still open at the end of the test method is not a leak yet.
 * <p>
 * The code integrating the test framework calls {@link #allowDuring(TestManagedTransaction)} before the test method,
 * and {@link #verifyAndClear()} once the transaction has ended, on the same thread. Without these calls, no check is
 * postponed.
 * <p>
 * Known limit: when JUnit 5 or 6 executes the test methods concurrently, a thread waiting for the dynamic tests of a test
 * factory can execute another test in the meantime. A leak of this other test can then be reported by the test factory.
 */
public class PendingConnectionLeakChecks {

    private static final ThreadLocal<PendingConnectionLeakChecks> OF_CURRENT_THREAD
            = new ThreadLocal<PendingConnectionLeakChecks>();

    private final TestManagedTransaction testManagedTransaction;

    // Several checks can wait for the end of the same transaction: those of the dynamic tests of a JUnit 5 test factory,
    // or those of a TestNG test method and of its configuration methods
    private final List<ConnectionLeakListener> checks = new ArrayList<ConnectionLeakListener>();

    private PendingConnectionLeakChecks(TestManagedTransaction testManagedTransaction) {
        this.testManagedTransaction = testManagedTransaction;
    }

    public static void allowDuring(TestManagedTransaction testManagedTransaction) {
        OF_CURRENT_THREAD.set(new PendingConnectionLeakChecks(testManagedTransaction));
    }

    /**
     * @return false if nothing executes the check later: the connections have to be checked now
     */
    static boolean postpone(ConnectionLeakListener check) {
        PendingConnectionLeakChecks pendingChecks = OF_CURRENT_THREAD.get();
        if (pendingChecks == null || !pendingChecks.testManagedTransaction.isActive()) {
            return false;
        }
        pendingChecks.checks.add(check);
        return true;
    }

    /**
     * Executes the checks postponed on this thread, and reports the leaks.
     */
    public static void verifyAndClear() {
        PendingConnectionLeakChecks pendingChecks = OF_CURRENT_THREAD.get();
        OF_CURRENT_THREAD.remove();
        if (pendingChecks == null) {
            return;
        }
        List<PerfIssue> perfIssues = pendingChecks.findPerfIssues();
        if (!perfIssues.isEmpty()) {
            PerfIssuesToFormat perfIssuesToFormat = new PerfIssuesToFormat(perfIssues, PerfIssuesFormat.STANDARD);
            LatePerfIssueReporter.INSTANCE.report(Collections.singletonList(perfIssuesToFormat));
        }
    }

    private List<PerfIssue> findPerfIssues() {
        List<PerfIssue> perfIssues = new ArrayList<PerfIssue>();
        for (ConnectionLeakListener check : checks) {
            PerfIssue perfIssue = check.verifyPendingCheck();
            if (perfIssue != PerfIssue.NONE) {
                perfIssues.add(perfIssue);
            }
        }
        return perfIssues;
    }

}
