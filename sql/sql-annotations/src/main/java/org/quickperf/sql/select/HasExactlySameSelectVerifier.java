/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.select.analysis.SelectAnalysis;

import java.lang.annotation.Annotation;

/**
 * Verifier of {@link org.quickperf.sql.annotation.ExpectNoDuplicateSelects} and of the deprecated
 * {@link org.quickperf.sql.annotation.DisableSameSelects}.
 */
public class HasExactlySameSelectVerifier implements VerifiablePerformanceIssue<Annotation, SelectAnalysis> {

    public static final HasExactlySameSelectVerifier INSTANCE = new HasExactlySameSelectVerifier();

    private HasExactlySameSelectVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(Annotation annotation
                                   , SelectAnalysis selectAnalysis) {

        if(selectAnalysis.hasSameSelects()) {
            return new PerfIssue("Same SELECT statements");
        }

        return PerfIssue.NONE;

    }

}
