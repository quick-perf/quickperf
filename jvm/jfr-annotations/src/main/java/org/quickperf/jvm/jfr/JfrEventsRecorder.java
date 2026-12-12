/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr;

import org.openjdk.jmc.common.item.IItemCollection;
import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;
import org.quickperf.jvm.jfr.profiler.JdkFlightRecorderProfilerFactory;
import org.quickperf.jvm.jfr.profiler.JvmProfiler;
import org.quickperf.perfrecording.RecordablePerformance;

public class JfrEventsRecorder implements RecordablePerformance<JfrRecording> {

    private final JvmProfiler jfrProfiler = JdkFlightRecorderProfilerFactory.getJdkFlightRecorderProfiler();

    private JfrRecording jfrRecording;

    @Override
    public void startRecording(TestExecutionContext testExecutionContext) {
        WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
        jfrProfiler.startProfiling(workingFolder.getPath());
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {
        WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
        jfrProfiler.stopProfiling(workingFolder.getPath());
    }

    @Override
    public JfrRecording findRecord(TestExecutionContext testExecutionContext) {
        if (jfrRecording != null) {
            return jfrRecording;
        }
        JFREventsLoader jfrEventsLoader = new JFREventsLoader();
        WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
        IItemCollection jfrEvents = jfrEventsLoader.loadJfrEventsFrom(workingFolder);
        jfrRecording = new JfrRecording(jfrEvents);
        return jfrRecording;
    }

    @Override
    public void cleanResources() { }

}
