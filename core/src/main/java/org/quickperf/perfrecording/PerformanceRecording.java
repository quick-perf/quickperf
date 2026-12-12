/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.perfrecording;

import org.quickperf.TestExecutionContext;

import java.util.List;

public class PerformanceRecording {

    public static final PerformanceRecording INSTANCE = new PerformanceRecording();

    private PerformanceRecording() {}

    public void start(TestExecutionContext testExecutionContext) {
        List<RecordablePerformance> perfRecordersToExecuteBeforeTestMethod = testExecutionContext.getPerfRecordersToExecuteBeforeTestMethod();
        int numberOfPerfRecordersToExecuteBeforeTestMethod = perfRecordersToExecuteBeforeTestMethod.size();
        for (int i = 0; i < numberOfPerfRecordersToExecuteBeforeTestMethod; i++) {
            RecordablePerformance recordablePerformance = perfRecordersToExecuteBeforeTestMethod.get(i);
            recordablePerformance.startRecording(testExecutionContext);
        }
    }

    public void stop(TestExecutionContext testExecutionContext) {
        List<RecordablePerformance> perfRecordersToExecuteAfterTestMethod = testExecutionContext.getPerfRecordersToExecuteAfterTestMethod();
        for (int i = 0; i < perfRecordersToExecuteAfterTestMethod.size() ; i++) {
            RecordablePerformance recordablePerformance = perfRecordersToExecuteAfterTestMethod.get(i);
            recordablePerformance.stopRecording(testExecutionContext);
        }
    }

}
