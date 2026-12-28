/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.unusedconnection.ConnectionObtainedByTheCodeInATransaction;
import org.quickperf.spring.springboottest.unusedconnection.FirstUseOfALazyDataSource;
import org.quickperf.spring.springboottest.unusedconnection.RolledBackTransactionWithoutSql;
import org.quickperf.spring.springboottest.unusedconnection.TransactionAwareConnections;
import org.quickperf.spring.springboottest.unusedconnection.TransactionWithSql;
import org.quickperf.spring.springboottest.unusedconnection.TransactionWithoutSql;
import org.quickperf.spring.springboottest.unusedconnection.TransactionWithoutSqlAndLazyConnection;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootUnusedConnectionTest {

    @ParameterizedTest
    @ValueSource(classes = {
              TransactionWithoutSql.class
            , RolledBackTransactionWithoutSql.class
    })
    void should_report_the_connection_of_a_transaction_without_sql(Class<?> testClass) {

        // GIVEN
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport)
                .contains("[PERF] Database connection obtained but not used")
                .contains("If Spring manages the transaction, it obtains the connection when the transaction begins");

    }

    @Test
    void should_not_mention_spring_if_the_code_only_opens_and_closes_the_connection() {

        // GIVEN
        Class<?> testClass = ConnectionObtainedByTheCodeInATransaction.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport)
                .contains("[PERF] Database connection obtained but not used")
                .doesNotContain("If Spring manages the transaction");

    }

    @Test
    void should_report_a_transaction_aware_connection_only_if_it_takes_a_connection_from_the_target() {

        // GIVEN
        Class<?> testClass = TransactionAwareConnections.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();
        assertThat(jUnit5TestsResult.getErrorReport()).contains("takes_a_connection_from_the_target");

    }

    @ParameterizedTest
    @ValueSource(classes = {
              TransactionWithSql.class
            , TransactionWithoutSqlAndLazyConnection.class
            , FirstUseOfALazyDataSource.class
    })
    void should_not_report_a_connection(Class<?> testClass) {

        // GIVEN
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).as(jUnit5TestsResult.getErrorReport()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();

    }

}
