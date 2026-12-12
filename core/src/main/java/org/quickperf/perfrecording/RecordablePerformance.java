/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.perfrecording;

import org.quickperf.TestExecutionContext;

public interface RecordablePerformance<R extends PerfRecord> {

    RecordablePerformance NONE = new RecordablePerformance() {

        @Override
        public void startRecording(TestExecutionContext testExecutionContext) {}

        @Override
        public void stopRecording(TestExecutionContext testExecutionContext) { }

        @Override
        public PerfRecord findRecord(TestExecutionContext testExecutionContext) {
            return PerfRecord.NONE.NONE;
        }

        @Override
        public void cleanResources() { }

        @Override
        public String toString() {
            return "No performance recording.";
        }

    };

    void startRecording(TestExecutionContext testExecutionContext);

    void stopRecording(TestExecutionContext testExecutionContext);

    R findRecord(TestExecutionContext testExecutionContext);

    void cleanResources();
}
