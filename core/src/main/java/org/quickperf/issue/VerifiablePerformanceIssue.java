/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

import org.quickperf.measure.PerfMeasure;

import java.lang.annotation.Annotation;

public interface VerifiablePerformanceIssue<A extends Annotation, V extends PerfMeasure> {

    VerifiablePerformanceIssue NO_VERIFIABLE_PERF_ISSUE = new VerifiablePerformanceIssue() {
        @Override
        public PerfIssue verifyPerfIssue(Annotation annotation, PerfMeasure measure) {
            return PerfIssue.NONE;
        }
    };

    PerfIssue verifyPerfIssue(A annotation, V measure);

}
