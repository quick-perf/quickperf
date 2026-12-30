/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.JdbcSuggestion;

import java.util.List;

public class SqlStatementBatchVerifier implements VerifiablePerformanceIssue<ExpectJdbcBatching, SqlBatchSizes> {

    public static final SqlStatementBatchVerifier INSTANCE = new SqlStatementBatchVerifier();

    private SqlStatementBatchVerifier() {}

    @Override
    public PerfIssue verifyPerfIssue(ExpectJdbcBatching annotation, SqlBatchSizes measuredSqlBatchSizes) {

        int expectedBatchSize = annotation.batchSize();

        boolean userHasGivenBatchSize = expectedBatchSize != -1;
        if (userHasGivenBatchSize) {
            return verifyBatchSize(expectedBatchSize, measuredSqlBatchSizes);
        }

        return verifyThatStatementsAreNotSentOneByOne(measuredSqlBatchSizes);

    }

    private PerfIssue verifyThatStatementsAreNotSentOneByOne(SqlBatchSizes measuredSqlBatchSizes) {

        List<StatementCount> statements = measuredSqlBatchSizes.getStatementsSentTooManyTimes();
        if (statements.isEmpty()) {
            return PerfIssue.NONE;
        }

        StringBuilder description = new StringBuilder();
        boolean nothingIsBatched = largestOf(measuredSqlBatchSizes.getValue()) == 0;
        if (nothingIsBatched) {
            description.append("JDBC batching is disabled.")
                       .append(System.lineSeparator())
                       .append(JdbcSuggestion.BATCHING.getMessage())
                       .append(System.lineSeparator())
                       .append(System.lineSeparator());
        }
        description.append("The same statement is sent one by one several times:");
        for (StatementCount statement : statements) {
            description.append(System.lineSeparator())
                       .append("\t* ").append(statement.getValue()).append(" times: ").append(statement.getSql());
            for (String hint : statement.getHints(ClassPath.INSTANCE)) {
                description.append(System.lineSeparator())
                           .append("\t  ").append(hint);
            }
        }
        return new PerfIssue(description.toString());

    }

    private PerfIssue verifyBatchSize(int expectedBatchSize, SqlBatchSizes measuredSqlBatchSizes) {

        int[] measuredBatchSizes = measuredSqlBatchSizes.getValue();
        if (measuredBatchSizes.length == 0) {
            return PerfIssue.NONE;
        }

        // A 0 batch size means that an execution is not batched
        if (expectedBatchSize > 0 && contains(measuredBatchSizes, 0)) {
            return buildNotBatchedPerfIssue(expectedBatchSize, measuredSqlBatchSizes.getStatementsNotBatched());
        }

        int largestBatchSize = largestOf(measuredBatchSizes);
        if (largestBatchSize != expectedBatchSize) {
            return buildNotRespectedBatchSizePerfIssue(expectedBatchSize, largestBatchSize);
        }

        List<StatementCount> statements = measuredSqlBatchSizes.getStatementsSentTooManyTimes();
        if (expectedBatchSize > 0 && !statements.isEmpty()) {
            StatementCount statement = statements.get(0);
            return new PerfIssue("Expected batch size <" + expectedBatchSize + ">, but the same statement was sent "
                               + statement.getValue() + " times in a row with fewer rows: " + statement.getSql());
        }

        return PerfIssue.NONE;

    }

    private boolean contains(int[] batchSizes, int searchedBatchSize) {
        for (int batchSize : batchSizes) {
            if (batchSize == searchedBatchSize) {
                return true;
            }
        }
        return false;
    }

    private int largestOf(int[] batchSizes) {
        int largestBatchSize = 0;
        for (int batchSize : batchSizes) {
            largestBatchSize = Math.max(largestBatchSize, batchSize);
        }
        return largestBatchSize;
    }

    private PerfIssue buildNotBatchedPerfIssue(int expectedBatchSize, List<String> statementsNotBatched) {
        StringBuilder description = new StringBuilder(notRespectedBatchSize(expectedBatchSize, 0));
        description.append(" Not batched:");
        for (String statement : statementsNotBatched) {
            description.append(System.lineSeparator())
                       .append("\t* ").append(statement);
        }
        return new PerfIssue(description.toString());
    }

    private PerfIssue buildNotRespectedBatchSizePerfIssue(int expectedBatchSize, int measuredBatchSize) {
        return new PerfIssue(notRespectedBatchSize(expectedBatchSize, measuredBatchSize));
    }

    private String notRespectedBatchSize(int expectedBatchSize, int measuredBatchSize) {
        return "Expected batch size <" + expectedBatchSize
             + "> but is <" + measuredBatchSize + ">.";
    }

}
