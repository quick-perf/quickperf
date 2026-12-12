/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.update;

import net.ttddyy.dsproxy.QueryType;
import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.unit.Count;

public class UpdateCountMeasureExtractor implements ExtractablePerformanceMeasure<SqlExecutions, Count> {

    public static final UpdateCountMeasureExtractor INSTANCE = new UpdateCountMeasureExtractor();

    private UpdateCountMeasureExtractor() {}

    @Override
    public Count extractPerfMeasureFrom(SqlExecutions sqlExecutions) {
        long updateCount = sqlExecutions.retrieveQueryNumberOfType(QueryType.UPDATE);
        return new Count(updateCount);
    }

}
