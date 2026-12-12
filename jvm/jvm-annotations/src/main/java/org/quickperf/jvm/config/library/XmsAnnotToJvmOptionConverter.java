/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.config.library;

import org.quickperf.WorkingFolder;
import org.quickperf.jvm.allocation.JvmAllocationUnitFormatter;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.testlauncher.AnnotationToJvmOptionConverter;
import org.quickperf.testlauncher.JvmOption;
import org.quickperf.jvm.annotations.Xms;

import java.util.Collections;
import java.util.List;

class XmsAnnotToJvmOptionConverter implements AnnotationToJvmOptionConverter<Xms> {

    static final XmsAnnotToJvmOptionConverter INSTANCE = new XmsAnnotToJvmOptionConverter();

    private XmsAnnotToJvmOptionConverter() {}

    private final JvmAllocationUnitFormatter jvmAllocationUnitFormatter = JvmAllocationUnitFormatter.INSTANCE;

    @Override
    public List<JvmOption> convertToJvmOptions(Xms xms, WorkingFolder workingFolder) {
        AllocationUnit allocationUnit = xms.unit();
        String jvmOptionAsString = "-Xms" + xms.value() + jvmAllocationUnitFormatter.format(allocationUnit);
        JvmOption jvmOption = new JvmOption(jvmOptionAsString);
        return Collections.singletonList(jvmOption);
    }

}
