/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.repository;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import org.quickperf.WorkingFolder;
import org.quickperf.sql.SqlExecutions;

import java.util.List;

class SqlMemoryRepository implements SqlRepository{

    private SqlExecutions sqlExecutions = new SqlExecutions();

    @Override
    public void addQueryExecution(ExecutionInfo execInfo, List<QueryInfo> queries) {
        sqlExecutions.add(execInfo, queries);
    }

    @Override
    public void flush(WorkingFolder working) { }

    @Override
    public SqlExecutions findExecutedQueries(WorkingFolder workingFolder) {
        return sqlExecutions;
    }

    public void saveSqlExecutions(SqlExecutions sqlExecutions) {
        this.sqlExecutions = sqlExecutions;
    }

}
