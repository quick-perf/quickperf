/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.rss;

import org.quickperf.TestExecutionContext;
import org.quickperf.perfrecording.RecordablePerformance;

public class ProcessStatusRecorder implements RecordablePerformance<ProcessStatus> {
    ProcessStatusRepository processStatusRepository = new ProcessStatusRepository();

    @Override
    public void startRecording(TestExecutionContext testExecutionContext) {
        // nothing here, recording is done when stoping the recorder
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {
        ProcessStatus.record();
        processStatusRepository.save(ProcessStatus.getRecord(), testExecutionContext);
    }

    @Override
    public ProcessStatus findRecord(TestExecutionContext testExecutionContext) {
        processStatusRepository = new ProcessStatusRepository();
        return processStatusRepository.find(testExecutionContext);
    }

    @Override
    public void cleanResources() {
        ProcessStatus.reset();
    }
}
