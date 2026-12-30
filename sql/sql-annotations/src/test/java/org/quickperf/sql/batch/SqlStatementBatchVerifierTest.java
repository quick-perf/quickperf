/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.QueryType;
import org.junit.Test;
import org.quickperf.issue.PerfIssue;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.annotation.SqlAnnotationBuilder;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlStatementBatchVerifierTest {

    private final ExpectJdbcBatching expectJdbcBatchingWithBatchSizeOfThree = SqlAnnotationBuilder.expectJdbcBatching(3);

    @Test public void
    should_return_a_perf_issue_if_a_not_batched_execution_follows_a_batch() {

        // GIVEN
        SqlBatchSizes measuredBatchSizes = new SqlBatchSizes(new int[] {3, 0}
                , Arrays.asList("update Book set title=?", "delete from Author")
                , Collections.<StatementCount>emptyList());

        // WHEN
        PerfIssue perfIssue = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithBatchSizeOfThree, measuredBatchSizes);

        // THEN
        assertThat(perfIssue.getDescription().split(System.lineSeparator())).containsExactly(
                "Expected batch size <3> but is <0>. Not batched:"
              , "\t* update Book set title=?"
              , "\t* delete from Author"
        );

    }

    @Test public void
    should_return_no_perf_issue_if_the_last_batch_is_smaller_than_the_expected_batch_size() {

        // GIVEN
        SqlBatchSizes measuredBatchSizes = new SqlBatchSizes(new int[] {3, 2});

        // WHEN
        PerfIssue perfIssue = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithBatchSizeOfThree, measuredBatchSizes);

        // THEN
        assertThat(perfIssue).isEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_return_no_perf_issue_without_insert_update_and_delete_executions() {

        // GIVEN
        SqlBatchSizes measuredBatchSizes = new SqlBatchSizes(new int[0]);

        // WHEN
        PerfIssue perfIssue = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithBatchSizeOfThree, measuredBatchSizes);

        // THEN
        assertThat(perfIssue).isEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_return_no_perf_issue_if_batching_is_expected_to_be_disabled_and_executions_are_not_batched() {

        // GIVEN
        ExpectJdbcBatching expectJdbcBatchingWithZeroBatchSize = SqlAnnotationBuilder.expectJdbcBatching(0);
        SqlBatchSizes measuredBatchSizes = new SqlBatchSizes(new int[] {0});

        // WHEN
        PerfIssue perfIssue = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithZeroBatchSize, measuredBatchSizes);

        // THEN
        assertThat(perfIssue).isEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_return_a_perf_issue_if_batching_is_expected_to_be_disabled_and_an_execution_is_batched() {

        // GIVEN
        ExpectJdbcBatching expectJdbcBatchingWithZeroBatchSize = SqlAnnotationBuilder.expectJdbcBatching(0);
        SqlBatchSizes measuredBatchSizes = new SqlBatchSizes(new int[] {0, 1});

        // WHEN
        PerfIssue perfIssue = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithZeroBatchSize, measuredBatchSizes);

        // THEN
        assertThat(perfIssue.getDescription()).isEqualTo("Expected batch size <0> but is <1>.");

    }

    @Test public void
    should_return_no_perf_issue_if_a_batch_between_two_full_batches_is_smaller_than_the_expected_batch_size() {

        // GIVEN
        SqlBatchSizes measuredBatchSizes = new SqlBatchSizes(new int[] {2, 3, 1});

        // WHEN
        PerfIssue perfIssue = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithBatchSizeOfThree, measuredBatchSizes);

        // THEN
        assertThat(perfIssue).isEqualTo(PerfIssue.NONE);

    }

    @Test public void
    should_return_a_perf_issue_if_the_largest_batch_does_not_have_the_expected_batch_size() {

        // WHEN
        PerfIssue tooSmall = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithBatchSizeOfThree, new SqlBatchSizes(new int[] {1, 2}));
        PerfIssue tooLarge = SqlStatementBatchVerifier.INSTANCE.verifyPerfIssue(expectJdbcBatchingWithBatchSizeOfThree, new SqlBatchSizes(new int[] {3, 4}));

        // THEN
        assertThat(tooSmall.getDescription()).isEqualTo("Expected batch size <3> but is <2>.");
        assertThat(tooLarge.getDescription()).isEqualTo("Expected batch size <3> but is <4>.");

    }

    @Test public void
    should_give_each_statement_sent_one_by_one_with_what_to_look_at() {

        // WHEN
        String description = descriptionOf(new int[] {1, 30}
                , new StatementCount("insert into Book (id) values (?)", QueryType.INSERT, 5, true, true)
                , new StatementCount("update Book set title=? where id=?", QueryType.UPDATE, 2, false, false)
        );

        // THEN
        assertThat(description.split(System.lineSeparator())).containsExactly(
                "The same statement is sent one by one several times:"
              , "\t* 5 times: insert into Book (id) values (?)"
              , "\t  Is there an executeBatch() for each row?"
              , "\t* 2 times: update Book set title=? where id=?"
              , "\t  Is it in a loop? One statement could change all the rows."
        );

    }

    @Test public void
    should_say_that_jdbc_batching_is_disabled_only_if_nothing_is_batched() {

        // GIVEN
        StatementCount insert = new StatementCount("insert into Book (id) values (?)", QueryType.INSERT, 2, false, true);

        // THEN
        assertThat(descriptionOf(new int[] {0}, insert))
                .startsWith("JDBC batching is disabled.")
                .contains("2 times: insert into Book");
        assertThat(descriptionOf(new int[] {0, 1}, insert)).doesNotContain("JDBC batching is disabled.");

    }

    private static String descriptionOf(int[] batchSizes, StatementCount... statementsSentTooManyTimes) {
        SqlBatchSizes measuredBatchSizes = new SqlBatchSizes(batchSizes, Collections.<String>emptyList(), Arrays.asList(statementsSentTooManyTimes));
        return SqlStatementBatchVerifier.INSTANCE
                .verifyPerfIssue(SqlAnnotationBuilder.expectJdbcBatching(), measuredBatchSizes)
                .getDescription();
    }

}
