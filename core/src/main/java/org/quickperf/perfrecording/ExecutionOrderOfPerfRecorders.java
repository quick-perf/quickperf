/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.perfrecording;

import java.util.*;

public class ExecutionOrderOfPerfRecorders {

    private final List<Class<? extends RecordablePerformance>> beforeTestMethod;

    private final List<Class<? extends RecordablePerformance>> afterTestMethod;

    public ExecutionOrderOfPerfRecorders(List<Class<? extends RecordablePerformance>> beforeTestMethod
                                       , List<Class<? extends RecordablePerformance>> afterTestMethod) {
        this.beforeTestMethod = beforeTestMethod;
        this.afterTestMethod = afterTestMethod;
    }

    public List<RecordablePerformance> sortPerfRecordersBeforeTestMethod(List<RecordablePerformance> unsortedPerfRecorder) {
        return sortPerfRecorders(unsortedPerfRecorder, beforeTestMethod);
    }

    private List<RecordablePerformance> sortPerfRecorders(List<RecordablePerformance> unsortedPerfRecorder
                                                       , List<Class<? extends RecordablePerformance>> orderedPerfRecorders) {
        Map<Class<? extends RecordablePerformance>, RecordablePerformance> perfRecorderInstanceByPerfRecorderClass
                = buildPerfRecorderInstanceByPerfRecorderClass(unsortedPerfRecorder);
        Set<Class<? extends RecordablePerformance>> perfRecorderClasses = perfRecorderInstanceByPerfRecorderClass.keySet();
        List<RecordablePerformance> sortedPerfRecorders = new ArrayList<>();
        for (Class<? extends RecordablePerformance> perfRecorderClass : orderedPerfRecorders) {
            if (perfRecorderClasses.contains(perfRecorderClass)) {
                sortedPerfRecorders.add(perfRecorderInstanceByPerfRecorderClass.get(perfRecorderClass));
            }
        }
        return sortedPerfRecorders;
    }

    private Map<Class<? extends RecordablePerformance>, RecordablePerformance> buildPerfRecorderInstanceByPerfRecorderClass(List<RecordablePerformance> perfRecorders) {
        Map<Class<? extends RecordablePerformance>, RecordablePerformance>
                perfRecorderInstanceByPerfRecorderClass = new HashMap<>();
        for (RecordablePerformance perfRecorder : perfRecorders) {
            perfRecorderInstanceByPerfRecorderClass.put(perfRecorder.getClass(), perfRecorder);
        }
        return perfRecorderInstanceByPerfRecorderClass;
    }

    public List<RecordablePerformance> sortPerfRecordersAfterTestMethod(List<RecordablePerformance> unsortedPerfRecorder) {
        return sortPerfRecorders(unsortedPerfRecorder, afterTestMethod);
    }

}
