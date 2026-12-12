/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;

import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;
import org.quickperf.perfrecording.RecordablePerformance;
import org.quickperf.repository.LongFileRepository;

import java.util.concurrent.TimeUnit;

public class ExecutionTimeRecorder implements RecordablePerformance<ExecutionTime> {

    private static final String EXECUTION_TIME_FILE_NAME = "execution-time.ser";

    private long startTimeInNanoSeconds;

    private long executionTimeInNanoSeconds;

    @Override
    public void startRecording(TestExecutionContext testExecutionContext) {
        startTimeInNanoSeconds = System.nanoTime();
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {

        executionTimeInNanoSeconds = System.nanoTime() - startTimeInNanoSeconds;

        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            String workingFolderPath = findWorkingFolderPathFrom(testExecutionContext);
            LongFileRepository longFileRepository = new LongFileRepository();
            longFileRepository.save( executionTimeInNanoSeconds
                                   , workingFolderPath
                                   , EXECUTION_TIME_FILE_NAME );
        }

    }

    private String findWorkingFolderPathFrom(TestExecutionContext testExecutionContext) {
        WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
        return workingFolder.getPath();
    }

    @Override
    public ExecutionTime findRecord(TestExecutionContext testExecutionContext) {
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            LongFileRepository longFileRepository = new LongFileRepository();
            String workingFolderPath = findWorkingFolderPathFrom(testExecutionContext);
            Long executionTimeInNanoSeconds = longFileRepository.find(workingFolderPath, EXECUTION_TIME_FILE_NAME);
            return new ExecutionTime(executionTimeInNanoSeconds, TimeUnit.NANOSECONDS);
        }
        return new ExecutionTime(executionTimeInNanoSeconds, TimeUnit.NANOSECONDS);
    }

    @Override
    public void cleanResources() {
    }

}
