/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.jdbcbatching.GroupedStatements;
import org.quickperf.spring.springboottest.jdbcbatching.JdbcBatchingOfALoop;
import org.quickperf.spring.springboottest.jdbcbatching.JdbcBatchingOfWebRequests;
import org.quickperf.spring.springboottest.jdbcbatching.StatementsSentOneByOne;
import org.quickperf.spring.springboottest.jdbcbatching.StatementsSentOneByOneWithoutBatchSize;
import org.quickperf.spring.springboottest.jdbcbatching.StatementsWithNothingToGroup;
import org.quickperf.sql.framework.ClassPath;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootJdbcBatchingTest {

    @Test
    void should_fail_if_each_batch_holds_one_row() {

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = JUnit5Tests.createInstance(StatementsSentOneByOne.class).run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isEqualTo(3);
        assertThat(jUnit5TestsResult.getErrorReport())
                .contains("5 times: insert into Book")
                .contains("Is there a flush(), a saveAndFlush() or a transaction for each row?")
                .contains("saveAll() can group these INSERTs.")
                .contains("3 times: insert into Book")
                .contains("2 times: insert into Author")
                .contains("2 times: insert into Book")
                .contains("spring.jpa.properties.hibernate.order_inserts=true can group these INSERTs")
                .doesNotContain("JDBC batching is disabled");

    }

    @Test
    void should_fail_if_a_loop_sends_statements_that_are_not_batched() {

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = JUnit5Tests.createInstance(StatementsSentOneByOneWithoutBatchSize.class).run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isEqualTo(3);
        assertThat(jUnit5TestsResult.getErrorReport())
                .contains("JDBC batching is disabled")
                .contains("2 times: insert into Book")
                .contains("4 times: insert into Book")
                .contains("2 times: update Book ")
                .contains("2 times: update BookOrder ");

    }

    @Test
    void should_pass_if_the_statements_are_grouped() {

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = JUnit5Tests.createInstance(GroupedStatements.class).run();

        // THEN
        assertThat(jUnit5TestsResult.getErrorReport()).doesNotContain("[PERF]");
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isEqualTo(4);

    }

    @Test
    void should_pass_if_there_is_nothing_to_group() {

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = JUnit5Tests.createInstance(StatementsWithNothingToGroup.class).run();

        // THEN
        assertThat(jUnit5TestsResult.getErrorReport()).doesNotContain("[PERF]");
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isEqualTo(2);

    }

    @Test
    void should_pass_if_each_web_request_sends_one_insert() {

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = JUnit5Tests.createInstance(JdbcBatchingOfWebRequests.class).run();

        // THEN
        assertThat(jUnit5TestsResult.getErrorReport()).doesNotContain("[PERF]");
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isEqualTo(2);

    }

    // Without Hibernate, the message can advise saveAll(). QuickPerf finds Spring Data JDBC with the name of one of its classes
    @Test
    void should_find_the_repositories_of_spring_data_jdbc() {
        assertThat(ClassPath.INSTANCE.containsJdbcRepository()).isTrue();
    }

    @Test
    void should_fail_if_a_web_request_or_a_test_sends_the_inserts_one_by_one() {

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = JUnit5Tests.createInstance(JdbcBatchingOfALoop.class).run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isEqualTo(3);
        assertThat(jUnit5TestsResult.getErrorReport())
                .contains("2 times: insert into Team (id, name) values (?, ?)")
                .contains("3 times: insert into Team (id, name) values (?, ?)");

    }

}
