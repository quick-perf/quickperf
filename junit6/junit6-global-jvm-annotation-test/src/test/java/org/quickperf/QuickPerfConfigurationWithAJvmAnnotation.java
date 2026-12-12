/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

import org.quickperf.config.SpecifiableGlobalAnnotations;
import org.quickperf.jvm.allocation.AllocationUnit;

import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.Collection;

import static org.quickperf.jvm.annotations.JvmAnnotationBuilder.heapSize;
import static org.quickperf.sql.annotation.SqlAnnotationBuilder.disableLikeWithLeadingWildcard;

public class QuickPerfConfigurationWithAJvmAnnotation implements SpecifiableGlobalAnnotations {

    public Collection<Annotation> specifyAnnotationsAppliedOnEachTest() {
        return Arrays.asList(heapSize(20, AllocationUnit.MEGA_BYTE)
                           , disableLikeWithLeadingWildcard());
    }

}
