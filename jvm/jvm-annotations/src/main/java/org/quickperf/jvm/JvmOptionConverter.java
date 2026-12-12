/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm;

import org.quickperf.jvm.annotations.JvmOptions;
import org.quickperf.testlauncher.JvmOption;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JvmOptionConverter {

    public static final JvmOptionConverter INSTANCE = new JvmOptionConverter();

    private JvmOptionConverter() {}

    public List<JvmOption> jvmOptionFrom(JvmOptions jvmOptions) {
        if (!jvmOptionsExist(jvmOptions)) {
            return Collections.emptyList();
        }
        String jvmOptionsAsAString = jvmOptions.value();
        List<String> jvmOptionsAsStrings = extractJvmOptionsAsStrings(jvmOptionsAsAString);
        return buildJvmOptionsAsObjects(jvmOptionsAsStrings);
    }

    private boolean jvmOptionsExist(JvmOptions jvmOptions) {
        String jvmOptionsAsAString = jvmOptions.value();
        return !jvmOptionsAsAString.isEmpty();
    }

    private List<String> extractJvmOptionsAsStrings(String jvmOptionsAsAString) {
        List<String> jvmOptionsAsStrings = new ArrayList<>();
        String[] splittedJvmOptions = jvmOptionsAsAString.split("\\s");
        for (String splittedJvmOption : splittedJvmOptions) {
            if(!splittedJvmOption.isEmpty()) {
                jvmOptionsAsStrings.add(splittedJvmOption);
            }
        }
        return jvmOptionsAsStrings;
    }

    private List<JvmOption> buildJvmOptionsAsObjects(List<String> jvmOptionsAsStrings) {
        List<JvmOption> jvmOptionsAsObjects = new ArrayList<>();
        for (String splittedJvmOption : jvmOptionsAsStrings) {
            JvmOption jvmOption = new JvmOption(splittedJvmOption);
            jvmOptionsAsObjects.add(jvmOption);
        }
        return jvmOptionsAsObjects;
    }

}
