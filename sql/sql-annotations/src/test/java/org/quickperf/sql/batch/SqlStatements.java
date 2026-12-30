/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;

import java.util.ArrayList;
import java.util.List;

/** Builds the statements and the executions that datasource-proxy gives to the recorder. */
class SqlStatements {

    static final int NOT_BATCHED = 0;

    private SqlStatements() {}

    static QueryInfo query(String sql, Object... values) {
        List<ParameterSetOperation> parameters = new ArrayList<>();
        // The last value first: the order of the setXxx calls is free
        for (int i = values.length; i > 0; i--) {
            parameters.add(new ParameterSetOperation(null, new Object[] {i, values[i - 1]}));
        }
        QueryInfo query = new QueryInfo(sql);
        query.getParametersList().add(parameters);
        return query;
    }

    /** @param rows the values of the parameters, for each row of the batch */
    static QueryInfo batch(String sql, Object[]... rows) {
        QueryInfo batch = new QueryInfo(sql);
        for (Object[] values : rows) {
            batch.getParametersList().addAll(query(sql, values).getParametersList());
        }
        return batch;
    }

    /** @param batchSize the number of rows of the batch, or {@link #NOT_BATCHED} */
    static ExecutionInfo execution(int batchSize, String connectionId) {
        ExecutionInfo execution = new ExecutionInfo();
        execution.setBatch(batchSize != NOT_BATCHED);
        execution.setBatchSize(batchSize);
        execution.setConnectionId(connectionId);
        return execution;
    }

}
