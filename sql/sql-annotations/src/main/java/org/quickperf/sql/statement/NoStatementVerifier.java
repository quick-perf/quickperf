/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.statement;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.measure.BooleanMeasure;

import java.lang.annotation.Annotation;

/**
 * Verifier of {@link org.quickperf.sql.annotation.ExpectNoStatements} and of the deprecated
 * {@link org.quickperf.sql.annotation.DisableStatements}.
 */
public class NoStatementVerifier implements VerifiablePerformanceIssue<Annotation, BooleanMeasure> {

    public static final NoStatementVerifier INSTANCE = new NoStatementVerifier();

    private NoStatementVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(Annotation annotation, BooleanMeasure noStatementExist) {

        Boolean noStatement = noStatementExist.getValue();
        if(noStatement) {
            return PerfIssue.NONE;
        }

        String description = "At least one Statement. Only PreparedStatement and CallableStatement were expected.";
        return new PerfIssue(description);

    }

}
