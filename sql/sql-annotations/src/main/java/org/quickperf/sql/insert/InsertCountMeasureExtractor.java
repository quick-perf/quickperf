/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.insert;

import net.ttddyy.dsproxy.QueryType;
import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.unit.Count;

public class InsertCountMeasureExtractor implements ExtractablePerformanceMeasure<SqlExecutions, Count> {

    public static final InsertCountMeasureExtractor INSTANCE = new InsertCountMeasureExtractor();

    private InsertCountMeasureExtractor() {}

    @Override
    public Count extractPerfMeasureFrom(SqlExecutions sqlExecutions) {
        long insertCount = sqlExecutions.retrieveQueryNumberOfType(QueryType.INSERT);
        String comment = sqlExecutions.toString();
        return new Count(insertCount, comment);
    }
}
