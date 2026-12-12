/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr.profiler;

import javax.management.*;
import java.io.File;
import java.lang.management.ManagementFactory;

class JdkFlightRecorderProfilerFromJava9 implements JvmProfiler {

    private final MBeanServer mBeanServer;

    private final ObjectName objectName;

    private Long recordingId;

    JdkFlightRecorderProfilerFromJava9() {
        this.mBeanServer = ManagementFactory.getPlatformMBeanServer();
        this.objectName = getObjectName();
    }

    private ObjectName getObjectName() {
        try {
            return new ObjectName("jdk.management.jfr:type=FlightRecorder");
        } catch (MalformedObjectNameException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void startProfiling(String workingFolderPath) {
        try {
            Long recordingId = (Long) mBeanServer.invoke(objectName, "newRecording", new Object[]{}, new String[0]);

            Object[] setConfigArgs = new Object[]{recordingId, "profile"};
            mBeanServer.invoke(objectName, "setPredefinedConfiguration", setConfigArgs, new String[]{long.class.getName(), String.class.getName()});

            Object[] startRecordingArgs = new Object[]{recordingId};
            mBeanServer.invoke(objectName, "startRecording", startRecordingArgs, new String[]{long.class.getName()});

            this.recordingId = recordingId;
        } catch (InstanceNotFoundException | MBeanException | ReflectionException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void stopProfiling(String workingFolderPath) {
        String jfrPath = workingFolderPath + File.separator + FlightRecorder.FILE_NAME;
        try {

            Object[] stopRecordingArgs = new Object[]{recordingId};
            mBeanServer.invoke(objectName, "stopRecording", stopRecordingArgs, new String[]{long.class.getName()});

            Object[] copyToArgs = new Object[]{recordingId, jfrPath};
            mBeanServer.invoke(objectName, "copyTo", copyToArgs, new String[]{long.class.getName(), String.class.getName()});

        } catch (InstanceNotFoundException | MBeanException | ReflectionException e) {
            throw new IllegalStateException(e);
        } finally {
            closeRecording();
        }

    }

    private void closeRecording() {
        try {
            Object[] closeRecordingArgs = new Object[]{recordingId};
            mBeanServer.invoke(objectName, "closeRecording", closeRecordingArgs, new String[]{long.class.getName()});
        } catch (InstanceNotFoundException | MBeanException | ReflectionException e) {
            throw new IllegalStateException(e);
        }
    }

}
