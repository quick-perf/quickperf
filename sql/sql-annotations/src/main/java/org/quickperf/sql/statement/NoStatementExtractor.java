/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.statement;

import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.measure.BooleanMeasure;
import org.quickperf.sql.SqlExecution;
import org.quickperf.sql.SqlExecutions;

public class NoStatementExtractor implements ExtractablePerformanceMeasure<SqlExecutions, BooleanMeasure> {

    public static final NoStatementExtractor INSTANCE = new NoStatementExtractor();

    private NoStatementExtractor() { }

    @Override
    public BooleanMeasure extractPerfMeasureFrom(SqlExecutions sqlExecutions) {
        for (SqlExecution sqlExecution : sqlExecutions) {
            if (sqlExecution.withStatement()) {
                return BooleanMeasure.FALSE;
            }
        }
        return BooleanMeasure.TRUE;
    }

}
