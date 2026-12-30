/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.QueryType;
import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;
import org.quickperf.repository.ObjectFileRepository;
import org.quickperf.sql.QueryTypeRetriever;
import org.quickperf.sql.SqlRecorder;
import org.quickperf.sql.SqlRecorderRegistry;
import org.quickperf.sql.annotation.ExpectJdbcBatching;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SqlStatementBatchRecorder implements SqlRecorder<SqlBatchSizes> {

    private static final String BATCH_FILE_NAME = "ExpectJdbcBatching.ser";

    // Several threads can write concurrently: the threads of the test, and
    // the worker threads taking the fallback of SqlRecorderRegistry. The
    // synchronized wrapper makes each write atomic, and visible to the
    // assertion thread that later reads through findRecord().
    private final Set<Integer> differentBatchSizes =
            Collections.synchronizedSet(new LinkedHashSet<Integer>());

    private final Set<String> statementsNotBatched =
            Collections.synchronizedSet(new LinkedHashSet<String>());

    // Replaced when the recording starts, from the attributes of @ExpectJdbcBatching
    private volatile IgnoredStatements ignoredStatements = new IgnoredStatements();

    private volatile OneByOneCounter oneByOneCounter = new OneByOneCounter(-1);

    // True when an insert, update or delete was recorded while the SQL could
    // be attributed to several recording tests: the batch sizes and the counts
    // may include executions of a sibling test. A select broadcast to several
    // tests does not change them.
    private volatile boolean crossTestContamination;

    @Override
    public void startRecording(TestExecutionContext testExecutionContext) {
        ExpectJdbcBatching expectJdbcBatching = findExpectJdbcBatchingIn(testExecutionContext);
        if (expectJdbcBatching != null) {
            ignoredStatements = new IgnoredStatements(expectJdbcBatching.ignoredTables());
            oneByOneCounter = new OneByOneCounter(expectJdbcBatching.batchSize());
        }
        SqlRecorderRegistry.INSTANCE.register(this);
    }

    private ExpectJdbcBatching findExpectJdbcBatchingIn(TestExecutionContext testExecutionContext) {
        if (testExecutionContext == null || testExecutionContext.getPerfAnnotations() == null) {
            return null;
        }
        for (Annotation annotation : testExecutionContext.getPerfAnnotations()) {
            if (annotation instanceof ExpectJdbcBatching) {
                return (ExpectJdbcBatching) annotation;
            }
        }
        return null;
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {
        SqlRecorderRegistry.unregister(this);
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
            ObjectFileRepository objectFileRepository = ObjectFileRepository.INSTANCE;
            objectFileRepository.save(workingFolder, BATCH_FILE_NAME, buildSqlBatchSizes());
        }
    }

    private SqlBatchSizes buildSqlBatchSizes() {
        return new SqlBatchSizes(toIntArray(differentBatchSizes)
                               , new ArrayList<>(statementsNotBatched)
                               , oneByOneCounter.getStatementsSentTooManyTimes());
    }

    @Override
    public SqlBatchSizes findRecord(TestExecutionContext testExecutionContext) {

        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            ObjectFileRepository objectFileRepository = ObjectFileRepository.INSTANCE;
            WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
            return (SqlBatchSizes) objectFileRepository.find(workingFolder.getPath()
                                                           , BATCH_FILE_NAME);
        }

        SqlBatchSizes sqlBatchSizes = buildSqlBatchSizes();

        // Read after copying the batch sizes and the counts: a thread sets the
        // flag before recording its execution, so the flag covers every copied
        // execution attributed to several tests. Single-shot per test:
        // findRecord returns a new record on every call, so the contamination
        // is reported once.
        boolean crossTestContamination = this.crossTestContamination;
        this.crossTestContamination = false;

        if (crossTestContamination) {
            // SqlBatchSizes.verifyRecord() turns the tag into a perf issue
            // failing the test.
            sqlBatchSizes.markCrossTestContamination();
        }
        return sqlBatchSizes;
    }

    @Override
    public void addQueryExecution(ExecutionInfo execInfo, List<QueryInfo> queries) {
        if (isEmptyBatch(execInfo) || isRefusedByTheDatabase(execInfo)) {
            return;
        }
        // Statement.addBatch(sql) gives one query for each row of the batch: the batch is still sent only once
        Map<String, List<QueryInfo>> queriesByStatement = new LinkedHashMap<>();
        Map<String, QueryType> typeByStatement = new HashMap<>();
        for (QueryInfo query : queries) {
            QueryType queryType = QueryTypeRetriever.INSTANCE.typeOf(query);
            if (!isInsertOrUpdateOrDelete(queryType) || ignoredStatements.contain(query.getQuery())) {
                continue;
            }
            if (SqlRecorderRegistry.isSqlOfCurrentThreadAttributedToSeveralTests()) {
                crossTestContamination = true;
            }
            String statement = statementOf(query, queryType);
            if (execInfo.getBatchSize() == 0) {
                // Without the values, so that a loop gives one statement. Before the batch size: a 0 that another thread
                // reads always comes with its statement
                statementsNotBatched.add(NormalizedSql.of(query.getQuery()));
            }
            differentBatchSizes.add(execInfo.getBatchSize());
            if (!queriesByStatement.containsKey(statement)) {
                queriesByStatement.put(statement, new ArrayList<QueryInfo>());
            }
            queriesByStatement.get(statement).add(query);
            typeByStatement.put(statement, queryType);
        }
        for (String statement : queriesByStatement.keySet()) {
            oneByOneCounter.add(statement, queriesByStatement.get(statement), typeByStatement.get(statement), execInfo);
        }
    }

    // Hibernate writes the type of the entity in the INSERT: values (?, 'CardPayment', ?). An INSERT of another type cannot
    // be in the same batch. Without a parameter, all the values are written in the SQL: they do not tell a loop apart.
    private String statementOf(QueryInfo query, QueryType queryType) {
        boolean insertWithParameters = queryType == QueryType.INSERT && hasParameters(query);
        return insertWithParameters ? NormalizedSql.withValues(query.getQuery()) : NormalizedSql.of(query.getQuery());
    }

    private boolean hasParameters(QueryInfo query) {
        return !query.getParametersList().isEmpty() && !query.getParametersList().get(0).isEmpty();
    }

    // For example, a test that saves the same ISBN twice, to check that the second one is refused
    private boolean isRefusedByTheDatabase(ExecutionInfo execInfo) {
        return execInfo.getThrowable() != null;
    }

    private boolean isEmptyBatch(ExecutionInfo execInfo) {
        // An executeBatch() with nothing added sends no SQL, but its batch size is 0, like an unbatched execution.
        // It is ignored, so that a recorded 0 batch size always means an unbatched execution
        return execInfo.isBatch() && execInfo.getBatchSize() == 0;
    }

    private int[] toIntArray(Set<Integer> sizes) {
        // Manual synchronization because Collections.synchronizedSet documents
        // that iteration MUST be performed inside a synchronized(sizes) block
        // - the wrapper synchronizes single operations but not multi-op
        // iterators. Snapshot under the lock, then build the int[] without
        // the lock held.
        Integer[] snapshot;
        synchronized (sizes) {
            snapshot = sizes.toArray(new Integer[0]);
        }
        int[] array = new int[snapshot.length];
        for (int i = 0; i < snapshot.length; i++) {
            array[i] = snapshot[i];
        }
        return array;
    }

    private boolean isInsertOrUpdateOrDelete(QueryType queryType) {
        return     queryType.equals(QueryType.INSERT)
                || queryType.equals(QueryType.UPDATE)
                || queryType.equals(QueryType.DELETE);
    }

    @Override
    public void cleanResources() {
        crossTestContamination = false;
        // The thread recording the SQL of a timed-out test can keep running,
        // for example in a JDBC call ignoring the interrupt, and never stop
        // recording. Without this, the test would stay a recording test, and
        // the SQL of the worker threads of the next tests would be attributed
        // to several tests. Unregistering again has no effect.
        SqlRecorderRegistry.unregister(this);
    }

}
