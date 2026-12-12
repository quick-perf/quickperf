/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.measure.BooleanMeasure;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;

public class ConnectionLeakVerifier implements VerifiablePerformanceIssue<ExpectNoConnectionLeak, BooleanMeasure>  {

    public static final ConnectionLeakVerifier INSTANCE = new ConnectionLeakVerifier();

    private ConnectionLeakVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(ExpectNoConnectionLeak annotation, BooleanMeasure connectionLeak) {
        if(connectionLeak.isTrue()) {
            return new PerfIssue("Database connection leak");
        }
        return PerfIssue.NONE;
    }

}
