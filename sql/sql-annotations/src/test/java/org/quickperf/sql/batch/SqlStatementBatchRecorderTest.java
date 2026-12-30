/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import org.junit.After;
import org.junit.Test;
import org.quickperf.TestExecutionContext;
import org.quickperf.issue.PerfIssue;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.annotation.SqlAnnotationBuilder;

import java.lang.annotation.Annotation;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.quickperf.sql.batch.SqlStatements.NOT_BATCHED;
import static org.quickperf.sql.batch.SqlStatements.execution;
import static org.quickperf.sql.batch.SqlStatements.query;

public class SqlStatementBatchRecorderTest {

    private static final String INSERT_BOOK = "insert into Book (isbn) values (?)";

    private final SqlStatementBatchRecorder recorder = new SqlStatementBatchRecorder();

    @After
    public void cleanResources() {
        recorder.cleanResources();
    }

    @Test public void
    should_not_record_a_statement_that_the_database_refuses() {

        // GIVEN
        ExecutionInfo refusedExecution = execution(NOT_BATCHED, "transaction 2");
        refusedExecution.setThrowable(new SQLException("Unique index or primary key violation"));

        // WHEN
        record(INSERT_BOOK, execution(NOT_BATCHED, "transaction 1"));
        record(INSERT_BOOK, refusedExecution);

        // THEN
        assertThat(perfIssueOf(SqlAnnotationBuilder.expectJdbcBatching())).isEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_record_a_statement_not_marked_as_successful_when_the_database_does_not_refuse_it() {

        // GIVEN
        ExecutionInfo execution = execution(NOT_BATCHED, "transaction 1");
        execution.setSuccess(false);

        // WHEN
        record(INSERT_BOOK, execution);
        record(INSERT_BOOK, execution);

        // THEN
        assertThat(perfIssueOf(SqlAnnotationBuilder.expectJdbcBatching())).isNotEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_not_record_the_ignored_tables_with_an_expected_batch_size() {

        // GIVEN
        ExpectJdbcBatching batchSizeOfThirty = SqlAnnotationBuilder.expectJdbcBatching(30);
        recorder.startRecording(contextWith(batchSizeOfThirty));

        // WHEN
        record("UPDATE BATCH_STEP_EXECUTION set VERSION = ? where STEP_EXECUTION_ID = ?", execution(NOT_BATCHED, "transaction 1"));
        record("update Book_SEQ set next_val=? where next_val=?", execution(NOT_BATCHED, "transaction 1"));
        record(INSERT_BOOK, execution(30, "transaction 1"));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThirty)).isEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_not_record_the_ignored_tables_of_the_annotation() {

        // GIVEN
        ExpectJdbcBatching batchSizeOfThirty = SqlAnnotationBuilder.expectJdbcBatching(30, "SETTINGS");
        recorder.startRecording(contextWith(batchSizeOfThirty));

        // WHEN
        record("UPDATE SETTINGS set VALUE = ? where ID = ?", execution(NOT_BATCHED, "transaction 1"));
        record(INSERT_BOOK, execution(30, "transaction 1"));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThirty)).isEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_find_the_statements_sent_one_by_one_between_the_ones_on_the_ignored_tables() {

        // GIVEN
        ExpectJdbcBatching ignoringTheSettings = SqlAnnotationBuilder.expectJdbcBatching("SETTINGS");
        recorder.startRecording(contextWith(ignoringTheSettings));

        // WHEN
        record(INSERT_BOOK, execution(1, "transaction 1"));
        record("UPDATE SETTINGS set VALUE = ? where ID = ?", execution(NOT_BATCHED, "transaction 1"));
        record(INSERT_BOOK, execution(1, "transaction 2"));

        // THEN
        assertThat(perfIssueOf(ignoringTheSettings).getDescription()).contains("2 times: " + INSERT_BOOK);

    }

    @Test public void
    should_count_from_the_batch_size_of_the_annotation() {

        // GIVEN
        ExpectJdbcBatching batchSizeOfThirty = SqlAnnotationBuilder.expectJdbcBatching(30);
        recorder.startRecording(contextWith(batchSizeOfThirty));

        // WHEN
        record(INSERT_BOOK, execution(30, "transaction 1"));
        record(INSERT_BOOK, execution(20, "transaction 1"));
        record(INSERT_BOOK, execution(20, "transaction 1"));
        record(INSERT_BOOK, execution(20, "transaction 1"));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThirty).getDescription()).isEqualTo(
                "Expected batch size <30>, but the same statement was sent 3 times in a row with fewer rows: " + INSERT_BOOK);

    }

    @Test public void
    should_name_once_each_statement_that_is_not_batched_with_an_expected_batch_size() {

        // GIVEN
        ExpectJdbcBatching batchSizeOfThirty = SqlAnnotationBuilder.expectJdbcBatching(30, "SETTINGS");
        recorder.startRecording(contextWith(batchSizeOfThirty));

        // WHEN
        record("insert into Author (name) values (?)", execution(30, "transaction 1"));
        record("insert into Author (name) values (?)", execution(1, "transaction 1"));
        record("UPDATE SETTINGS set VALUE = ? where ID = ?", execution(NOT_BATCHED, "transaction 1"));
        record("update Book set title = 'Dune' where id = 1", execution(NOT_BATCHED, "transaction 1"));
        record("update Book set title = 'Emma' where id = 2", execution(NOT_BATCHED, "transaction 1"));
        record("insert into Loan (id, title) values (1, ?)", execution(NOT_BATCHED, "transaction 1"));
        record("insert into Loan (id, title) values (2, ?)", execution(NOT_BATCHED, "transaction 1"));
        record(INSERT_BOOK, execution(NOT_BATCHED, "transaction 1"));
        // Batched later in the test
        record(INSERT_BOOK, execution(30, "transaction 1"));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThirty).getDescription().split(System.lineSeparator())).containsExactly(
                "Expected batch size <30> but is <0>. Not batched:"
              , "\t* update Book set title = ? where id = ?"
              , "\t* insert into Loan (id, title) values (?, ?)"
              , "\t* " + INSERT_BOOK
        );

    }

    @Test public void
    should_count_once_a_batch_of_a_statement_without_parameters() {

        // GIVEN
        ExpectJdbcBatching batchSizeOfThirty = SqlAnnotationBuilder.expectJdbcBatching(30);
        recorder.startRecording(contextWith(batchSizeOfThirty));

        // WHEN Statement.addBatch(sql) is called for each row
        recorder.addQueryExecution(execution(30, "transaction 1"), insertsOfBooks(30));
        recorder.addQueryExecution(execution(5, "transaction 1"), insertsOfBooks(5));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThirty)).isEqualTo(PerfIssue.NONE);

        // WHEN
        recorder.addQueryExecution(execution(5, "transaction 1"), insertsOfBooks(5));
        recorder.addQueryExecution(execution(5, "transaction 1"), insertsOfBooks(5));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThirty).getDescription()).contains("sent 3 times in a row with fewer rows");

    }

    @Test public void
    should_compare_all_the_rows_of_a_batch_of_a_statement_without_parameters() {

        // GIVEN
        ExpectJdbcBatching batchSizeOfThree = SqlAnnotationBuilder.expectJdbcBatching(3);
        recorder.startRecording(contextWith(batchSizeOfThree));
        recorder.addQueryExecution(execution(3, "transaction 1"), titlesOfBooks("Dune", 1, 2, 3));

        // WHEN the same books are changed each time
        recorder.addQueryExecution(execution(2, "transaction 1"), titlesOfBooks("Draft", 1, 2));
        recorder.addQueryExecution(execution(2, "transaction 1"), titlesOfBooks("Reviewed", 1, 2));
        recorder.addQueryExecution(execution(2, "transaction 1"), titlesOfBooks("Published", 1, 2));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThree)).isEqualTo(PerfIssue.NONE);

        // WHEN only the first book is the same each time
        recorder.addQueryExecution(execution(2, "transaction 1"), titlesOfBooks("Dune", 1, 4));
        recorder.addQueryExecution(execution(2, "transaction 1"), titlesOfBooks("Dune", 1, 5));

        // THEN
        assertThat(perfIssueOf(batchSizeOfThree).getDescription()).contains("sent 3 times in a row with fewer rows");

    }

    private static List<QueryInfo> titlesOfBooks(String title, int... ids) {
        List<QueryInfo> updates = new ArrayList<>();
        for (int id : ids) {
            updates.add(query("update Book set title = '" + title + "' where id = " + id));
        }
        return updates;
    }

    private static List<QueryInfo> insertsOfBooks(int numberOfBooks) {
        List<QueryInfo> inserts = new ArrayList<>();
        for (int i = 0; i < numberOfBooks; i++) {
            inserts.add(query("insert into Book (isbn) values ('" + i + "')"));
        }
        return inserts;
    }

    @Test public void
    should_start_recording_without_annotation() {

        // WHEN
        recorder.startRecording(null);
        recorder.startRecording(mock(TestExecutionContext.class));
        recorder.startRecording(contextWith());
        record(INSERT_BOOK, execution(NOT_BATCHED, "transaction 1"));

        // THEN
        assertThat(perfIssueOf(SqlAnnotationBuilder.expectJdbcBatching())).isEqualTo(PerfIssue.NONE);

    }

    private void record(String sql, ExecutionInfo execution) {
        recorder.addQueryExecution(execution, Collections.singletonList(query(sql, 1, 2)));
    }

    private PerfIssue perfIssueOf(ExpectJdbcBatching annotation) {
        SqlBatchSizes batchSizes = recorder.findRecord(mock(TestExecutionContext.class));
        return SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(annotation, batchSizes);
    }

    private static TestExecutionContext contextWith(Annotation... annotations) {
        TestExecutionContext testExecutionContext = mock(TestExecutionContext.class);
        when(testExecutionContext.getPerfAnnotations()).thenReturn(annotations);
        return testExecutionContext;
    }

}
