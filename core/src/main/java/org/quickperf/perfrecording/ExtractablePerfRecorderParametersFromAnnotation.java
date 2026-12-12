/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.perfrecording;

import java.lang.annotation.Annotation;

public interface ExtractablePerfRecorderParametersFromAnnotation<A extends Annotation, P extends PerfRecorderParameters> {

    ExtractablePerfRecorderParametersFromAnnotation NONE = new ExtractablePerfRecorderParametersFromAnnotation() {

        @Override
        public PerfRecorderParameters extractFrom(Annotation annotation) {
            return PerfRecorderParameters.NONE;
        }

    };

    P extractFrom(A annotation);

}
