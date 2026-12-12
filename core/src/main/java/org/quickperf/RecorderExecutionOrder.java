/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

import org.quickperf.perfrecording.RecordablePerformance;

public class RecorderExecutionOrder implements Comparable<RecorderExecutionOrder> {

    private final Class<? extends RecordablePerformance> perfRecorderClass;

    private final int executionPriority;

    public RecorderExecutionOrder(Class<? extends RecordablePerformance> perfRecorderClass, int executionPriority) {
        this.perfRecorderClass = perfRecorderClass;
        this.executionPriority = executionPriority;
    }

    public Class<? extends RecordablePerformance> getPerfRecorderClass() {
        return perfRecorderClass;
    }

    public int getExecutionPriority() {
        return executionPriority;
    }

    @Override
    public int compareTo(RecorderExecutionOrder other) {
        return this.executionPriority - other.executionPriority;
    }

}
