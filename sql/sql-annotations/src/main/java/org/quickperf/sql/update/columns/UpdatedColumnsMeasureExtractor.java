/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.update.columns;

import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.SqlExecutions;

public class UpdatedColumnsMeasureExtractor implements ExtractablePerformanceMeasure<SqlExecutions, NumberOfUpdatedColumnsStatisticsMeasure> {

    public static final UpdatedColumnsMeasureExtractor INSTANCE = new UpdatedColumnsMeasureExtractor();

    private UpdatedColumnsMeasureExtractor() { }

    @Override
    public NumberOfUpdatedColumnsStatisticsMeasure extractPerfMeasureFrom(SqlExecutions sqlExecutions) {
        return new NumberOfUpdatedColumnsStatisticsMeasure(sqlExecutions.getUpdatedColumnsStatistics()
                                                         , sqlExecutions.toString());
    }

}