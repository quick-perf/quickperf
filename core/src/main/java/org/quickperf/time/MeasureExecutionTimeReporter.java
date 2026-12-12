/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;

import org.quickperf.annotation.MeasureExecutionTime;
import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;

public class MeasureExecutionTimeReporter implements VerifiablePerformanceIssue<MeasureExecutionTime, ExecutionTime>  {

    public static final MeasureExecutionTimeReporter INSTANCE = new MeasureExecutionTimeReporter();

    private MeasureExecutionTimeReporter() {}

    private final ExecutionTimeFormatter formatter = ExecutionTimeFormatter.INSTANCE;

    @Override
    public PerfIssue verifyPerfIssue(MeasureExecutionTime annotation, ExecutionTime measuredExecutionTime) {
        System.out.println("[QUICK PERF] Execution time of the test method: " + formatter.formatAndAppendNanoSeconds(measuredExecutionTime)
                          + System.lineSeparator()
                          + ExecutionTimeWarning.INSTANCE.toString()
                          );
        return PerfIssue.NONE;
    }

}
