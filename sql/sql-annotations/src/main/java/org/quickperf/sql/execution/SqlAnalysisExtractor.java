/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.execution;

import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.sql.select.analysis.SelectAnalysis;
import org.quickperf.sql.select.analysis.SelectAnalysisExtractor;
import org.quickperf.unit.Count;

public class SqlAnalysisExtractor implements ExtractablePerformanceMeasure<SqlExecutions, SqlAnalysis> {

    public static final SqlAnalysisExtractor INSTANCE = new SqlAnalysisExtractor();

    private SqlAnalysisExtractor() { }

    @Override
    public SqlAnalysis extractPerfMeasureFrom(SqlExecutions sqlExecutions) {
        SelectAnalysis selectAnalysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(sqlExecutions);
        Count queriesSendingNumber = new Count(sqlExecutions.getNumberOfExecutions());
        return new SqlAnalysis(queriesSendingNumber, selectAnalysis, sqlExecutions);
    }

}
