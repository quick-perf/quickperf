/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.config.library;

import org.quickperf.WorkingFolder;
import org.quickperf.jvm.allocation.JvmAllocationUnitFormatter;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.testlauncher.AnnotationToJvmOptionConverter;
import org.quickperf.testlauncher.JvmOption;

import java.util.ArrayList;
import java.util.List;

class HeapSizeAnnotToJvmOptionConverter implements AnnotationToJvmOptionConverter<HeapSize> {

    static final HeapSizeAnnotToJvmOptionConverter INSTANCE = new HeapSizeAnnotToJvmOptionConverter();

    private final JvmAllocationUnitFormatter jvmAllocationUnitFormatter = JvmAllocationUnitFormatter.INSTANCE;

    private HeapSizeAnnotToJvmOptionConverter() {}

    @Override
    public List<JvmOption> convertToJvmOptions(HeapSize heapSize, WorkingFolder workingFolder) {

        List<JvmOption> jvmOptions = new ArrayList<>(2);
        AllocationUnit allocationUnit = heapSize.unit();
        int heapValue = heapSize.value();

        String allocationUnitAsString = jvmAllocationUnitFormatter.format(allocationUnit);

        String xmsJvmOptionAsString = "-Xms" + heapValue + allocationUnitAsString;
        jvmOptions.add(new JvmOption(xmsJvmOptionAsString));

        String xmxJvmOptionAsString = "-Xmx" + heapValue + allocationUnitAsString;
        jvmOptions.add(new JvmOption(xmxJvmOptionAsString));

        return jvmOptions;
    }
}
