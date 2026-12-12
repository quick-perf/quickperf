/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr.profiler;

import javax.management.*;
import java.io.File;
import java.lang.management.ManagementFactory;

class OracleJdkFlightRecorderProfilerBeforeJava9 implements JvmProfiler {

    private final String name = "1";

    private final MBeanServer mBeanServer;

    private final ObjectName objectName;

    OracleJdkFlightRecorderProfilerBeforeJava9() {
        this.mBeanServer = ManagementFactory.getPlatformMBeanServer();
        this.objectName = getObjectName();
    }

    private ObjectName getObjectName() {
        try {
            return new ObjectName("com.sun.management:type=DiagnosticCommand");
        } catch (MalformedObjectNameException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void startProfiling(String workingFolderPath) {
        try {
            Object[] jfrStartArgs = new Object[]{new String[]{"name=" + name, "settings=" + "profile.jfc"}};
            mBeanServer.invoke(objectName, "jfrStart", jfrStartArgs, new String[]{String[].class.getName()});
        } catch (InstanceNotFoundException | MBeanException | ReflectionException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void stopProfiling(String workingFolderPath) {
        try {
            Object[] jfrStopArgs = new Object[]{new String[]{"name=" + name, "filename=" + workingFolderPath + File.separator + FlightRecorder.FILE_NAME, "compress=" + false}};
            mBeanServer.invoke(objectName, "jfrStop", jfrStopArgs, new String[]{String[].class.getName()});
        } catch (InstanceNotFoundException | MBeanException | ReflectionException e) {
            throw new IllegalStateException(e);
        }
    }

}
