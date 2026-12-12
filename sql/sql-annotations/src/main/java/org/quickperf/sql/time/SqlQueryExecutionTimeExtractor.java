/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.time;

import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.SqlExecution;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.time.ExecutionTime;

import java.util.concurrent.TimeUnit;

public class SqlQueryExecutionTimeExtractor implements ExtractablePerformanceMeasure<SqlExecutions, ExecutionTime> {

	public static final SqlQueryExecutionTimeExtractor INSTANCE = new SqlQueryExecutionTimeExtractor();
	
	private SqlQueryExecutionTimeExtractor() {}

	@Override
	public ExecutionTime extractPerfMeasureFrom(SqlExecutions perfRecord) {
		
		long maxExecutionTime = 0;
		
		for (SqlExecution execution : perfRecord) {

			long executionTime = execution.getElapsedTime();

			if(executionTime > maxExecutionTime) {
				maxExecutionTime = executionTime;
			}

		}
		
		return new ExecutionTime(maxExecutionTime, TimeUnit.MILLISECONDS);
	}

}
