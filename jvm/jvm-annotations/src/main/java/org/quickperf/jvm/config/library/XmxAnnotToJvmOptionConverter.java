/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.config.library;

import org.quickperf.WorkingFolder;
import org.quickperf.jvm.allocation.JvmAllocationUnitFormatter;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.Xmx;
import org.quickperf.testlauncher.AnnotationToJvmOptionConverter;
import org.quickperf.testlauncher.JvmOption;

import java.util.Collections;
import java.util.List;

class XmxAnnotToJvmOptionConverter implements AnnotationToJvmOptionConverter<Xmx> {

    static final XmxAnnotToJvmOptionConverter INSTANCE = new XmxAnnotToJvmOptionConverter();

    private XmxAnnotToJvmOptionConverter() { }

    private final JvmAllocationUnitFormatter jvmAllocationUnitFormatter = JvmAllocationUnitFormatter.INSTANCE;

    @Override
    public List<JvmOption> convertToJvmOptions(Xmx xmx, WorkingFolder workingFolder) {
        AllocationUnit allocationUnit = xmx.unit();
        String jvmParamOption = "-Xmx" + xmx.value() + jvmAllocationUnitFormatter.format(allocationUnit);
        JvmOption jvmOption = new JvmOption(jvmParamOption);
        return Collections.singletonList(jvmOption);
    }

}
