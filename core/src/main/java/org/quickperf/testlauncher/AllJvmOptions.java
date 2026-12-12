/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testlauncher;

import org.quickperf.HeapDump;
import org.quickperf.WorkingFolder;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AllJvmOptions {

    private final JvmOption heapDumpOnOomJvmOption = new JvmOption("-XX:+HeapDumpOnOutOfMemoryError");

    private final Set<JvmOption> allJvmOptions;

    private AllJvmOptions(Set<JvmOption> allJvmOptions) {
        this.allJvmOptions = allJvmOptions;
    }

    public static class Builder {

        private final Set<JvmOption> allJvmOptions = new LinkedHashSet<>();

        public Builder addOptions(List<JvmOption> jvmOptions) {
            allJvmOptions.addAll(jvmOptions);
            return this;
        }

        public AllJvmOptions build() {
            return new AllJvmOptions(allJvmOptions);
        }
    }

    public List<String> asStrings(WorkingFolder workingFolder) {

        List<JvmOption> jvmOptions = new ArrayList<>(allJvmOptions);

        jvmOptions.add(heapDumpOnOomJvmOption);

        JvmOption heapDumpPathJvmOption = buildHeapDumpPathJvmParam(workingFolder);
        jvmOptions.add(heapDumpPathJvmOption);

        return toStringList(jvmOptions);

    }

    private List<String> toStringList(List<JvmOption> jvmOptions) {
        List<String> jvmParamsAsStrings = new ArrayList<>();
        for (JvmOption jvmOption : jvmOptions) {
            jvmParamsAsStrings.add(jvmOption.asString());
        }
        return jvmParamsAsStrings;
    }

    private JvmOption buildHeapDumpPathJvmParam(WorkingFolder workingFolder) {
        String workingFolderPath = workingFolder.getPath();
        String heapDumpFilePath = workingFolderPath + File.separator + HeapDump.HEAP_DUMP_NAME;
        return new JvmOption("-XX:HeapDumpPath=" + heapDumpFilePath);
    }

}
