/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.gc;

import org.quickperf.WorkingFolder;
import org.quickperf.jvm.annotations.UseGC;
import org.quickperf.testlauncher.AnnotationToJvmOptionConverter;
import org.quickperf.testlauncher.JvmOption;

import java.util.List;

public class UseGcAnnotToJvmOptionConverter implements AnnotationToJvmOptionConverter<UseGC> {

    public static final UseGcAnnotToJvmOptionConverter INSTANCE = new UseGcAnnotToJvmOptionConverter();

    private UseGcAnnotToJvmOptionConverter() { }

    @Override
    public List<JvmOption> convertToJvmOptions(UseGC useGcAnnotation, WorkingFolder workingFolder) {
        return useGcAnnotation.value().getJvmOptions();
    }

}
