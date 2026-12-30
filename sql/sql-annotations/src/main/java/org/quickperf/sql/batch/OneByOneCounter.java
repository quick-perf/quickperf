/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.QueryType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Counts how many times the same INSERT, UPDATE or DELETE is sent one by one: not batched, or in a batch of 1 row.
 * <p>
 * The count of a statement goes up when the same statement comes again in a row, or in the same transaction, even with
 * other statements between. Otherwise, it starts again at 1. A batch of 2 rows or more sets it back to 0.
 * <ul>
 * <li>An UPDATE or a DELETE of the same rows does not count again (see {@link ChangedRows}).</li>
 * <li>Another web request starts the count again at 1 (see {@link WebRequest}).</li>
 * </ul>
 * With an expected batch size of n, it counts the batches with fewer than n rows, and only in a row.
 */
class OneByOneCounter {

    private static final int LIMIT = 2;

    private static final int LIMIT_WITH_AN_EXPECTED_BATCH_SIZE = 3;

    private final int expectedBatchSize;

    private final Map<String, StatementCount> highestCounts = new LinkedHashMap<>();

    // The statements of several threads cannot share a batch
    private final Map<Long, CountsOfAThread> countsByThread = new HashMap<>();

    private static class CountsOfAThread {

        private final Map<String, Count> countByStatement = new HashMap<>();

        private String previousStatement;

    }

    private static class Count {

        private int value;

        private String connectionId;

        private Object webRequest;

        private String rows;

    }

    /** @param expectedBatchSize the batch size given by the test, 0 or less without a batch size to reach */
    OneByOneCounter(int expectedBatchSize) {
        this.expectedBatchSize = expectedBatchSize;
    }

    /**
     * @param statement the {@link NormalizedSql} of the queries
     * @param queries   only one, except for a batch of a statement without parameters: one for each row
     */
    synchronized void add(String statement, List<QueryInfo> queries, QueryType type, ExecutionInfo execution) {

        int batchSize = execution.getBatchSize();

        CountsOfAThread counts = countsOfTheCurrentThread();
        Count count = counts.countByStatement.get(statement);
        if (count == null) {
            count = new Count();
            counts.countByStatement.put(statement, count);
        }

        // A transaction keeps the same connection
        String connectionId = execution.getConnectionId();
        Object webRequest = execution.getCustomValue(WebRequest.CUSTOM_VALUE, Object.class);
        boolean grouped = batchSize >= (hasAnExpectedBatchSize() ? expectedBatchSize : 2);
        String rows = type == QueryType.INSERT || grouped ? null : ChangedRows.of(queries);

        boolean inARow = statement.equals(counts.previousStatement);
        boolean inTheSameTransaction = connectionId != null && connectionId.equals(count.connectionId);
        boolean inTheSameWebRequest = webRequest == count.webRequest;
        boolean comesAgain = inTheSameWebRequest && (inARow || (inTheSameTransaction && !hasAnExpectedBatchSize()));
        boolean sameRows = count.value > 0 && rows != null && rows.equals(count.rows);

        counts.previousStatement = statement;
        count.connectionId = connectionId;
        count.webRequest = webRequest;
        count.rows = rows;

        if (grouped) {
            count.value = 0;
        } else if (!comesAgain) {
            count.value = 1;
        } else if (!sameRows) {
            count.value++;
        }

        StatementCount highestCount = highestCounts.get(statement);
        if (highestCount == null || count.value > highestCount.getValue()) {
            highestCounts.put(statement, new StatementCount(statement, type, count.value, execution.isBatch(), inARow));
        }

    }

    private boolean hasAnExpectedBatchSize() {
        return expectedBatchSize > 0;
    }

    private CountsOfAThread countsOfTheCurrentThread() {
        long threadId = Thread.currentThread().getId();
        CountsOfAThread counts = countsByThread.get(threadId);
        if (counts == null) {
            counts = new CountsOfAThread();
            countsByThread.put(threadId, counts);
        }
        return counts;
    }

    synchronized List<StatementCount> getStatementsSentTooManyTimes() {
        int limit = hasAnExpectedBatchSize() ? LIMIT_WITH_AN_EXPECTED_BATCH_SIZE : LIMIT;
        List<StatementCount> statements = new ArrayList<>();
        for (StatementCount highestCount : highestCounts.values()) {
            if (highestCount.getValue() >= limit) {
                statements.add(highestCount);
            }
        }
        return statements;
    }

}
