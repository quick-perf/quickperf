/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.config;

import java.lang.annotation.Annotation;
import java.util.Collection;

/**
 * To apply annotations to each QuickPerf test, you can configure the annotations with a global scope. To do this, implement the <code>SpecifiableGlobalAnnotation</code>s interface
 * and locate the implementation in an <code>org.quickperf</code> package.
 *@see <a href="https://github.com/quick-perf/doc/wiki/QuickPerf#annotation-scopes"><i>QuickPerf annotations
 *scopes</i></a>
 *@see <a href="https://github.com/quick-perf/doc/wiki/QuickPerf-test"><i>QuickPerf test</i></a>
 */
public interface SpecifiableGlobalAnnotations {

    /**
     * Allows to define the annotations applying to each QuickPerf test.
     * @return the annotations applying to each QuickPerf test
     */
    Collection<Annotation> specifyAnnotationsAppliedOnEachTest();

}
