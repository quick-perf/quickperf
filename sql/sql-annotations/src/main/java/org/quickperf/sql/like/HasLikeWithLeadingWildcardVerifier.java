/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.like;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.measure.BooleanMeasure;
import org.quickperf.sql.annotation.DisableLikeWithLeadingWildcard;

public class HasLikeWithLeadingWildcardVerifier implements VerifiablePerformanceIssue<DisableLikeWithLeadingWildcard, BooleanMeasure> {

    public static final HasLikeWithLeadingWildcardVerifier INSTANCE = new HasLikeWithLeadingWildcardVerifier();

    private HasLikeWithLeadingWildcardVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(DisableLikeWithLeadingWildcard annotation, BooleanMeasure likeWithLeadingWildcardMeasure) {

        if(likeWithLeadingWildcardMeasure.getValue()) {
            return new PerfIssue("Like with leading wildcard detected (% or _)");
        }

        return PerfIssue.NONE;

    }
}
