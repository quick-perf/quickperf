/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

import org.quickperf.config.SpecifiableGlobalAnnotations;
import org.quickperf.sql.annotation.SqlAnnotationBuilder;

import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.Collections;

/**
 * Annotations with a global scope: QuickPerf applies them to each test, and finds this class in the org.quickperf
 * package. Under continuous testing (mvn quarkus:test), only the class loader of the tested application sees it.
 * <p>
 * Only two scenario classes execute a delete statement, on purpose, and expect this global annotation:
 * GlobalAnnotationsTest (globalannotation package) checks how QuickPerf applies the global annotations, and
 * DisableQuickPerfTest (sqlannotation package) checks that {@code @DisableQuickPerf} also disables them. This global
 * annotation does not change the result of the other scenarios.
 */
public class QuickPerfConfiguration implements SpecifiableGlobalAnnotations {

    @Override
    public Collection<Annotation> specifyAnnotationsAppliedOnEachTest() {
        return Collections.<Annotation>singletonList(SqlAnnotationBuilder.expectMaxDelete(0));
    }

}
