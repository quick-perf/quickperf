/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testlauncher;

import org.quickperf.WorkingFolder;

import java.lang.annotation.Annotation;
import java.util.Collections;
import java.util.List;

public interface AnnotationToJvmOptionConverter<A extends Annotation> {

    AnnotationToJvmOptionConverter NONE = new AnnotationToJvmOptionConverter() {
        @Override
        public List<JvmOption> convertToJvmOptions(Annotation annotation, WorkingFolder workingFolder) {
            return Collections.emptyList();
        }
    };

    List<JvmOption> convertToJvmOptions(A annotation, WorkingFolder workingFolder);

}
