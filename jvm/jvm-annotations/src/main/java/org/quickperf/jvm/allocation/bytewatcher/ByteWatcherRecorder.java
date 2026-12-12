/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation.bytewatcher;

import org.quickperf.TestExecutionContext;
import org.quickperf.jvm.allocation.Allocation;
import org.quickperf.jvm.allocation.AllocationRepository;
import org.quickperf.perfrecording.RecordablePerformance;

public class ByteWatcherRecorder implements RecordablePerformance<Allocation> {

    private AllocationRepository allocationRepository = new AllocationRepository();

    private ByteWatcherSingleThread byteWatcher;

    @Override
    public void startRecording(TestExecutionContext testExecutionContext) {
        byteWatcher = new ByteWatcherSingleThread(Thread.currentThread());
        byteWatcher.reset();
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {

        long calculatedAllocation = byteWatcher.calculateAllocations();
        int runnerAllocationOffset = testExecutionContext.getRunnerAllocationOffset();
        long allocationInBytes = calculatedAllocation - runnerAllocationOffset;

        allocationRepository.saveAllocationInBytes(allocationInBytes, testExecutionContext);

    }

    @Override
    public Allocation findRecord(TestExecutionContext testExecutionContext) {
        allocationRepository = new AllocationRepository();
        return allocationRepository.findAllocation(testExecutionContext);
    }

    @Override
    public void cleanResources() {
    }

}
