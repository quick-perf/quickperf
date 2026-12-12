/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.config.library;

import org.quickperf.jvm.JVM;
import org.quickperf.testlauncher.JvmOption;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class JfrJvmOptions {

    static final JfrJvmOptions INSTANCE = new JfrJvmOptions();

    private JfrJvmOptions() {}

    private static final List<JvmOption> JVM_OPTIONS = buildJvmOptions();

    private static List<JvmOption> buildJvmOptions() {
        List<JvmOption> jvmOptions = new ArrayList<>(4);
        JVM jvm = JVM.INSTANCE;
        if(jvm.type.isHotSpotJvm() && !jvm.version.isGreaterThanOrEqualTo11()) {
            jvmOptions.add(new JvmOption("-XX:+UnlockCommercialFeatures"));
        }
        jvmOptions.add(new JvmOption("-XX:+FlightRecorder"));

        jvmOptions.add(new JvmOption("-XX:+UnlockDiagnosticVMOptions"));
        jvmOptions.add(new JvmOption("-XX:+DebugNonSafepoints"));

        return Collections.unmodifiableList(jvmOptions);
    }

    List<JvmOption> getValues() {
        return JVM_OPTIONS;
    }

}
