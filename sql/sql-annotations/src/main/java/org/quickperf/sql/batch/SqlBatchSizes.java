/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import org.quickperf.issue.PerfIssue;
import org.quickperf.measure.PerfMeasure;
import org.quickperf.perfrecording.SelfVerifiablePerfRecord;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.unit.CountUnit;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/*
* Different batch sizes of batch executions, the statements that are not batched, and the ones sent one by one too many times.
*/
class SqlBatchSizes implements PerfMeasure<int[], CountUnit>, SelfVerifiablePerfRecord, Serializable {

    private static final String NO_COMMENT = "";

    private final int[] measuredBatchSizes;

    private final List<String> statementsNotBatched;

    private final List<StatementCount> statementsSentTooManyTimes;

    /** True when the batch executions were recorded while SQL of a worker
     * thread could not be attributed to a single test. */
    private volatile boolean crossTestContamination;

    SqlBatchSizes(int[] measuredBatchSizes) {
        this(measuredBatchSizes, Collections.<String>emptyList(), Collections.<StatementCount>emptyList());
    }

    SqlBatchSizes(int[] measuredBatchSizes, List<String> statementsNotBatched, List<StatementCount> statementsSentTooManyTimes) {
        this.measuredBatchSizes = measuredBatchSizes;
        this.statementsNotBatched = statementsNotBatched;
        this.statementsSentTooManyTimes = statementsSentTooManyTimes;
    }

    @Override
    public int[] getValue() {
        return measuredBatchSizes;
    }

    List<String> getStatementsNotBatched() {
        return statementsNotBatched;
    }

    List<StatementCount> getStatementsSentTooManyTimes() {
        return statementsSentTooManyTimes;
    }

    @Override
    public CountUnit getUnit() {
        return CountUnit.COUNT;
    }

    @Override
    public String getComment() {
        return NO_COMMENT;
    }

    void markCrossTestContamination() {
        crossTestContamination = true;
    }

    /** Batch sizes recorded under cross-test contamination may include
     * executions of a sibling test: the test fails with
     * {@link SqlExecutions#CROSS_TEST_CONTAMINATION_MESSAGE}, even if its
     * JDBC batching is respected. */
    @Override
    public PerfIssue verifyRecord() {
        if (crossTestContamination) {
            return new PerfIssue(SqlExecutions.CROSS_TEST_CONTAMINATION_MESSAGE);
        }
        return PerfIssue.NONE;
    }

}
