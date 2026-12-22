/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.reporter;

import org.quickperf.issue.PerfIssuesToFormat;

import java.util.Collection;

/**
 * Reports the performance issues that are only known when the test framework executes the code following the test
 * method. QuickPerf has then already reported the other issues of the test.
 * <p>
 * It throws the issue, unless the test framework adapter collects it: an error thrown by a TestNG configuration method
 * makes TestNG skip the next tests of the class.
 */
public class LatePerfIssueReporter {

    public static final LatePerfIssueReporter INSTANCE = new LatePerfIssueReporter();

    // Has a value on the threads whose test framework adapter collects the issue
    private final ThreadLocal<Collector> collectorOfCurrentThread = new ThreadLocal<Collector>();

    private LatePerfIssueReporter() { }

    private static class Collector {

        private AssertionError issue;

    }

    public void startCollecting() {
        collectorOfCurrentThread.set(new Collector());
    }

    /**
     * @return the issue reported on this thread since the call to {@link #startCollecting()}, or null
     */
    public AssertionError stopCollecting() {
        Collector collector = collectorOfCurrentThread.get();
        collectorOfCurrentThread.remove();
        return collector == null ? null : collector.issue;
    }

    public void report(Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat) {
        AssertionError issue = ThrowableBuilder.buildPerfIssuesAssertionError(groupOfPerfIssuesToFormat);
        Collector collector = collectorOfCurrentThread.get();
        if (collector == null) {
            throw issue;
        }
        collector.issue = issue;
    }

}
