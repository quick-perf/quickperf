/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.columns;

import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.unit.Count;

public class SelectedColumnNumberPerfMeasureExtractor implements ExtractablePerformanceMeasure<SqlExecutions, Count>  {

    public static final SelectedColumnNumberPerfMeasureExtractor INSTANCE = new SelectedColumnNumberPerfMeasureExtractor();

    private SelectedColumnNumberPerfMeasureExtractor() {}

    @Override
    public Count extractPerfMeasureFrom(SqlExecutions sqlExecutions) {
        long maxNumberOfColumns = sqlExecutions.getMaxNumberOfSelectedColumns();
        return new Count(maxNumberOfColumns);
    }

}
