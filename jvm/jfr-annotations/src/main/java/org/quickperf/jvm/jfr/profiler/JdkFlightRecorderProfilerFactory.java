/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr.profiler;

import org.quickperf.jvm.JVM;

public class JdkFlightRecorderProfilerFactory {

    private JdkFlightRecorderProfilerFactory() { }

    public static JvmProfiler getJdkFlightRecorderProfiler() {

        JVM jvm = JVM.INSTANCE;

        JVM.Type jvmType = jvm.type;
        JVM.Version jvmVersion = jvm.version;

        if (jvmType.isHotSpotJvm() && (jvmVersion.is7() || jvmVersion.is8())) {
            return new OracleJdkFlightRecorderProfilerBeforeJava9();
        } else if (
                   (jvmType.isHotSpotJvm() && jvmVersion.isGreaterThanOrEqualTo9())
                || (jvmType.isOpenJdkJvm() && (jvmVersion.is8() || jvmVersion.isGreaterThanOrEqualTo11()))
                  ) {
            return new JdkFlightRecorderProfilerFromJava9();
        }

        return JvmProfiler.NONE;

    }

}
