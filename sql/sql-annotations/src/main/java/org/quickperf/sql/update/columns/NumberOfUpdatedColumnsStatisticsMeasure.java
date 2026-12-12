/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.update.columns;

import org.quickperf.measure.PerfMeasure;
import org.quickperf.unit.NoUnit;

public class NumberOfUpdatedColumnsStatisticsMeasure implements PerfMeasure<NumberOfUpdatedColumnsStatistics, NoUnit> {

    private final NumberOfUpdatedColumnsStatistics numberOfUpdatedColumnsStatistics;

    private final String comment;

    public NumberOfUpdatedColumnsStatisticsMeasure(NumberOfUpdatedColumnsStatistics numberOfUpdatedColumnsStatistics
                                                 , String comment) {
        this.numberOfUpdatedColumnsStatistics = numberOfUpdatedColumnsStatistics;
        this.comment = comment;
    }

    @Override
    public NumberOfUpdatedColumnsStatistics getValue() {
        return numberOfUpdatedColumnsStatistics;
    }

    @Override
    public NoUnit getUnit() {
        return NoUnit.INSTANCE;
    }

    @Override
    public String getComment() {
        return comment;
    }

}
