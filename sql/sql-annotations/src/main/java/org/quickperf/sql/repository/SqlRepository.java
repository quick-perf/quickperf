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

public interface SqlRepository {

    void addQueryExecution(ExecutionInfo execInfo, List<QueryInfo> queries);

    void flush(WorkingFolder working);

    SqlExecutions findExecutedQueries(WorkingFolder workingFolder);

}
