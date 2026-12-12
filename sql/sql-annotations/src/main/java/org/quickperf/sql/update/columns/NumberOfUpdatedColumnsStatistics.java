/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.update.columns;

public class NumberOfUpdatedColumnsStatistics {

    private final long minColumnCount;

    private final long maxColumnCount;

    public NumberOfUpdatedColumnsStatistics(long minColumnCount, long maxColumnCount) {
        this.minColumnCount = minColumnCount;
        this.maxColumnCount = maxColumnCount;
    }

    public long getMin() {
        return minColumnCount;
    }

    public long getMax() {
        return maxColumnCount;
    }

}
