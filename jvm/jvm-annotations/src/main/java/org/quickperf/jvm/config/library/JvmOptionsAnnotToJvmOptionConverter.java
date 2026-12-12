/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.config.library;

import org.quickperf.WorkingFolder;
import org.quickperf.jvm.annotations.JvmOptions;
import org.quickperf.testlauncher.AnnotationToJvmOptionConverter;
import org.quickperf.testlauncher.JvmOption;
import org.quickperf.jvm.JvmOptionConverter;

import java.util.List;

class JvmOptionsAnnotToJvmOptionConverter implements AnnotationToJvmOptionConverter<JvmOptions> {

    static final JvmOptionsAnnotToJvmOptionConverter INSTANCE = new JvmOptionsAnnotToJvmOptionConverter();

    private final JvmOptionConverter jvmOptionConverter = JvmOptionConverter.INSTANCE;

    private JvmOptionsAnnotToJvmOptionConverter() {}

    @Override
    public List<JvmOption> convertToJvmOptions(JvmOptions jvmOptions, WorkingFolder workingFolder) {
        return jvmOptionConverter.jvmOptionFrom(jvmOptions);
    }
}
