/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.delete;

import net.ttddyy.dsproxy.QueryType;
import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.unit.Count;

public class DeleteCountMeasureExtractor implements ExtractablePerformanceMeasure<SqlExecutions, Count> {

    public static final DeleteCountMeasureExtractor INSTANCE = new DeleteCountMeasureExtractor();

    private DeleteCountMeasureExtractor() {}

    @Override
    public Count extractPerfMeasureFrom(SqlExecutions sqlExecutions) {
        long deleteCount = sqlExecutions.retrieveQueryNumberOfType(QueryType.DELETE);
        return new Count(deleteCount);
    }

}
