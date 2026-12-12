/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.execution;

import org.quickperf.measure.PerfMeasure;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.sql.select.analysis.SelectAnalysis;
import org.quickperf.unit.Count;
import org.quickperf.unit.NoUnit;

public class SqlAnalysis implements PerfMeasure {

    private final Count jdbcQueryExecutionNumber;

    private final SelectAnalysis selectAnalysis;

    private final SqlExecutions sqlExecutions;

    public SqlAnalysis(Count jdbcQueryExecutionNumber, SelectAnalysis selectAnalysis, SqlExecutions sqlExecutions) {
        this.jdbcQueryExecutionNumber = jdbcQueryExecutionNumber;
        this.selectAnalysis = selectAnalysis;
        this.sqlExecutions = sqlExecutions;
    }

    @Override
    public SqlAnalysis getValue() {
        return this;
    }

    @Override
    public NoUnit getUnit() {
        return NoUnit.INSTANCE;
    }

    @Override
    public String getComment() {
        return null;
    }

    public Count getJdbcQueryExecutionNumber() {
        return jdbcQueryExecutionNumber;
    }

    public SelectAnalysis getSelectAnalysis() {
        return selectAnalysis;
    }

    public SqlExecutions getSqlExecutions() {
        return sqlExecutions;
    }
}
