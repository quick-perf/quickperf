/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.select.analysis.SelectAnalysis;
import org.quickperf.sql.select.analysis.SelectAnalysis.SameSelectTypesWithDifferentParamValues;

import java.lang.annotation.Annotation;

/**
 * Verifier of {@link org.quickperf.sql.annotation.ExpectNoNPlusOneSelects} and of the deprecated
 * {@link org.quickperf.sql.annotation.DisableSameSelectTypesWithDifferentParamValues}.
 */
public class HasSameSelectTypesWithDiffParamValuesVerifier implements VerifiablePerformanceIssue<Annotation, SelectAnalysis> {

    public static final HasSameSelectTypesWithDiffParamValuesVerifier INSTANCE = new HasSameSelectTypesWithDiffParamValuesVerifier();

    private HasSameSelectTypesWithDiffParamValuesVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(Annotation annotation
                                   , SelectAnalysis selectAnalysis) {

        SameSelectTypesWithDifferentParamValues sameSelectTypesWithDifferentParamValues =
                selectAnalysis.getSameSelectTypesWithDifferentParamValues();

        if(sameSelectTypesWithDifferentParamValues.evaluate()) {
            String description =  "Same SELECT types with different parameter values";
            description += sameSelectTypesWithDifferentParamValues.getSuggestionToFixIt();
            return new PerfIssue(description);
        }

        return PerfIssue.NONE;

    }

}
