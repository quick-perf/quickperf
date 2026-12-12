/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import org.quickperf.perfrecording.PerfRecord;
import org.quickperf.perfrecording.RecordablePerformance;

import java.util.List;

public interface SqlRecorder<R extends PerfRecord> extends RecordablePerformance<R> {

    void addQueryExecution(ExecutionInfo execInfo, List<QueryInfo> queries);

}
