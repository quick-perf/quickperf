/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;

import org.quickperf.annotation.ExpectMaxExecutionTime;
import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;

import java.util.concurrent.TimeUnit;

public class MaxExecutionTimeVerifier implements VerifiablePerformanceIssue<ExpectMaxExecutionTime, ExecutionTime> {

    public static final MaxExecutionTimeVerifier INSTANCE = new MaxExecutionTimeVerifier();

    private final ExecutionTimeFormatter executionTimeFormatter = ExecutionTimeFormatter.INSTANCE;

    private final ExpectMaxExecutionTimeAnnotationFormatter annotationFormatter = ExpectMaxExecutionTimeAnnotationFormatter.INSTANCE;

    private MaxExecutionTimeVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectMaxExecutionTime annotation, ExecutionTime measuredExecutionTime) {

        ExecutionTime maxExpectedExecutionTime = buildMaxExpectedExecutionTimeFrom(annotation);

        if(measuredExecutionTime.isGreaterThan(maxExpectedExecutionTime)) {

            String description =
                      "Execution time of the test method expected to be less than"
                    + " " + "<" + annotationFormatter.format(annotation) + ">"
                    + " but is " + "<" + executionTimeFormatter.formatAndAppendNanoSeconds(measuredExecutionTime) + ">"
                    + System.lineSeparator()
                    + ExecutionTimeWarning.INSTANCE.toString()
                    ;
            
            return new PerfIssue(description);
        }

        return PerfIssue.NONE;

    }

    private ExecutionTime buildMaxExpectedExecutionTimeFrom(ExpectMaxExecutionTime annotation) {
        long maxExpectedExecutionTimeInNanoSeconds =
                  TimeUnit.HOURS.toNanos(annotation.hours())
                + TimeUnit.MINUTES.toNanos(annotation.minutes())
                + TimeUnit.SECONDS.toNanos(annotation.seconds())
                + TimeUnit.MILLISECONDS.toNanos(annotation.milliSeconds());
        return new ExecutionTime(maxExpectedExecutionTimeInNanoSeconds
                               , TimeUnit.NANOSECONDS);
    }

}
