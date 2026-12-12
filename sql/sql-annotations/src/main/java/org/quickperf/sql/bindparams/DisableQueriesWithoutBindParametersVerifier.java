/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.bindparams;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.measure.BooleanMeasure;

import java.lang.annotation.Annotation;

/**
 * Verifier of {@link org.quickperf.sql.annotation.ExpectNoInlinedParameters} and of the deprecated
 * {@link org.quickperf.sql.annotation.DisableQueriesWithoutBindParameters}.
 */
public class DisableQueriesWithoutBindParametersVerifier implements VerifiablePerformanceIssue<Annotation, BooleanMeasure> {

    public static final DisableQueriesWithoutBindParametersVerifier INSTANCE = new DisableQueriesWithoutBindParametersVerifier();

    private DisableQueriesWithoutBindParametersVerifier() {
    }

    @Override
    public PerfIssue verifyPerfIssue(final Annotation annotation, final BooleanMeasure areAllParametersBound) {

        if(!areAllParametersBound.getValue()) {
            return new PerfIssue("Query without bind parameters");
        }

        return PerfIssue.NONE;

    }

}
