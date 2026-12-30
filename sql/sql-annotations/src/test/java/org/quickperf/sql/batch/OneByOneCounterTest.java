/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryType;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.sql.batch.SqlStatements.NOT_BATCHED;
import static org.quickperf.sql.batch.SqlStatements.execution;
import static org.quickperf.sql.batch.SqlStatements.query;

public class OneByOneCounterTest {

    private static final String INSERT_BOOK = "insert into Book (title) values (?)";

    private static final String INSERT_AUTHOR = "insert into Author (name) values (?)";

    private static final String UPDATE_BOOK = "update Book set available=true where id=?";

    private static final String UPDATE_LOAN = "update Loan set closed=true where id=?";

    private OneByOneCounter counter = new OneByOneCounter(-1);

    @Test public void
    should_accept_a_statement_sent_once() {
        send(INSERT_BOOK, NOT_BATCHED, "transaction 1", "Dune");
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();
    }

    @Test public void
    should_count_an_insert_sent_again_in_a_row_in_another_transaction() {

        // WHEN
        send(INSERT_BOOK, NOT_BATCHED, "transaction 1", "Dune");
        send(INSERT_BOOK, NOT_BATCHED, "transaction 2", "Foundation");

        // THEN
        StatementCount statement = theOnlyStatementSentTooManyTimes();
        assertThat(statement.getSql()).isEqualTo(INSERT_BOOK);
        assertThat(statement.getValue()).isEqualTo(2);

    }

    @Test public void
    should_count_a_batch_of_one_row_like_a_statement_that_is_not_batched() {

        // WHEN
        send(INSERT_BOOK, 1, "transaction 1", "Dune");
        send(INSERT_BOOK, NOT_BATCHED, "transaction 1", "Foundation");
        send(INSERT_BOOK, 1, "transaction 1", "Hyperion");

        // THEN
        assertThat(theOnlyStatementSentTooManyTimes().getValue()).isEqualTo(3);

    }

    @Test public void
    should_count_an_update_sent_again_in_the_same_transaction_with_another_statement_between() {

        // WHEN
        send(UPDATE_BOOK, NOT_BATCHED, "transaction 1", 1);
        send(UPDATE_LOAN, NOT_BATCHED, "transaction 1", 1);
        send(UPDATE_BOOK, NOT_BATCHED, "transaction 1", 2);

        // THEN
        assertThat(theOnlyStatementSentTooManyTimes().getSql()).isEqualTo(UPDATE_BOOK);

    }

    @Test public void
    should_not_count_an_update_sent_again_in_another_transaction_with_another_statement_between() {

        // WHEN
        send(UPDATE_BOOK, NOT_BATCHED, "transaction 1", 1);
        send(UPDATE_LOAN, NOT_BATCHED, "transaction 1", 1);
        send(UPDATE_BOOK, NOT_BATCHED, "transaction 2", 2);

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

    }

    @Test public void
    should_count_only_in_a_row_without_connection_id() {

        // WHEN
        send(INSERT_BOOK, NOT_BATCHED, null, "Dune");
        send(INSERT_AUTHOR, NOT_BATCHED, null, "Frank Herbert");
        send(INSERT_BOOK, NOT_BATCHED, null, "Foundation");

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

        // WHEN
        send(INSERT_BOOK, NOT_BATCHED, null, "Hyperion");

        // THEN
        assertThat(theOnlyStatementSentTooManyTimes().getSql()).isEqualTo(INSERT_BOOK);

    }

    @Test public void
    should_start_the_count_again_after_a_batch_of_two_rows() {

        // WHEN
        send(INSERT_BOOK, NOT_BATCHED, "transaction 1", "Dune");
        send(INSERT_BOOK, 2, "transaction 1");
        send(INSERT_BOOK, NOT_BATCHED, "transaction 1", "Foundation");

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

    }

    @Test public void
    should_keep_the_highest_count() {

        // WHEN
        for (int i = 0; i < 4; i++) {
            send(INSERT_BOOK, 1, "transaction 1", "Title " + i);
        }
        send(INSERT_BOOK, 30, "transaction 1");
        send(INSERT_BOOK, 1, "transaction 1", "Dune");

        // THEN
        assertThat(theOnlyStatementSentTooManyTimes().getValue()).isEqualTo(4);

    }

    @Test public void
    should_not_count_again_an_update_of_the_same_row() {

        // GIVEN
        String update = "update Orders set status=?, version=? where id=? and version=?";

        // WHEN
        send(update, NOT_BATCHED, "transaction 1", "PAID", 1, 3, 0);
        send(INSERT_BOOK, NOT_BATCHED, "transaction 1", "Dune");
        send(update, NOT_BATCHED, "transaction 1", "SHIPPED", 2, 3, 1);

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

    }

    @Test public void
    should_count_an_update_of_other_rows_that_sets_the_column_of_its_where_clause() {

        // GIVEN
        String update = "update Book set author_id=null where author_id=?";

        // WHEN
        send(update, NOT_BATCHED, "transaction 1", 1);
        send(update, NOT_BATCHED, "transaction 1", 2);
        send(update, NOT_BATCHED, "transaction 1", 3);

        // THEN
        assertThat(theOnlyStatementSentTooManyTimes().getValue()).isEqualTo(3);

    }

    @Test public void
    should_not_count_again_a_delete_sent_page_by_page() {

        // GIVEN
        String delete = "delete from Log where id in (select id from Log limit 1000)";

        // WHEN
        send(delete, NOT_BATCHED, "transaction 1");
        send(delete, NOT_BATCHED, "transaction 1");
        send(delete, NOT_BATCHED, "transaction 1");

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

    }

    @Test public void
    should_count_together_the_statements_that_differ_only_by_their_inlined_values() {

        // WHEN
        send("insert into Book (title) values ('Dune')", NOT_BATCHED, "transaction 1");
        send("insert into Book (title) values ('Foundation')", NOT_BATCHED, "transaction 1");

        // THEN
        assertThat(theOnlyStatementSentTooManyTimes().getSql()).isEqualTo(INSERT_BOOK);

    }

    @Test public void
    should_count_per_thread() throws Exception {

        // WHEN
        for (int i = 0; i < 5; i++) {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    send(INSERT_BOOK, NOT_BATCHED, "transaction 1", "Dune");
                }
            });
            thread.start();
            thread.join();
        }

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

    }

    @Test public void
    should_accept_two_small_batches_in_a_row_but_not_three_with_an_expected_batch_size() {

        // GIVEN
        counter = new OneByOneCounter(30);

        // WHEN
        send(INSERT_BOOK, 30, "transaction 1");
        send(INSERT_BOOK, 10, "transaction 1");
        send(INSERT_BOOK, 5, "transaction 1");

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

        // WHEN
        send(INSERT_BOOK, 29, "transaction 1");

        // THEN
        assertThat(theOnlyStatementSentTooManyTimes().getValue()).isEqualTo(3);

    }

    @Test public void
    should_not_count_again_an_update_of_the_same_row_with_an_expected_batch_size() {

        // GIVEN
        counter = new OneByOneCounter(30);

        // WHEN
        send(UPDATE_LOAN, 1, "transaction 1", 1);
        send(UPDATE_LOAN, 1, "transaction 1", 1);
        send(UPDATE_LOAN, 1, "transaction 1", 1);

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

    }

    @Test public void
    should_count_only_in_a_row_with_an_expected_batch_size() {

        // GIVEN
        counter = new OneByOneCounter(30);

        // WHEN
        for (int i = 0; i < 4; i++) {
            send(INSERT_BOOK, 30, "transaction 1");
            send(INSERT_AUTHOR, 7, "transaction 1");
        }

        // THEN
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();

    }

    @Test public void
    should_not_count_together_the_statements_of_two_web_requests() {
        sendInAWebRequest("request 1", "Dune");
        sendInAWebRequest("request 2", "Foundation");
        assertThat(counter.getStatementsSentTooManyTimes()).isEmpty();
    }

    @Test public void
    should_count_the_statements_of_the_same_web_request() {
        sendInAWebRequest("request 1", "Dune");
        sendInAWebRequest("request 1", "Foundation");
        assertThat(theOnlyStatementSentTooManyTimes().getValue()).isEqualTo(2);
    }

    private void sendInAWebRequest(Object webRequest, String title) {
        ExecutionInfo execution = execution(NOT_BATCHED, "transaction 1");
        execution.addCustomValue(WebRequest.CUSTOM_VALUE, webRequest);
        counter.add(NormalizedSql.of(INSERT_BOOK), Collections.singletonList(query(INSERT_BOOK, title)), QueryType.INSERT, execution);
    }

    private StatementCount theOnlyStatementSentTooManyTimes() {
        List<StatementCount> statements = counter.getStatementsSentTooManyTimes();
        assertThat(statements).hasSize(1);
        return statements.get(0);
    }

    private void send(String sql, int batchSize, String connectionId, Object... values) {
        counter.add(NormalizedSql.of(sql), Collections.singletonList(query(sql, values)), typeOf(sql), execution(batchSize, connectionId));
    }

    private static QueryType typeOf(String sql) {
        if (sql.startsWith("insert")) {
            return QueryType.INSERT;
        }
        return sql.startsWith("update") ? QueryType.UPDATE : QueryType.DELETE;
    }

}
