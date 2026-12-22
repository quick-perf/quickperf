/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.springbatch.JobWithIgnoredTable;
import org.quickperf.spring.springboottest.springbatch.JobWithNPlusOneSelect;
import org.quickperf.spring.springboottest.springbatch.JobWithoutSql;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootBatchTest {

    @Test
    void should_not_report_the_selects_of_the_spring_batch_metadata_as_n_plus_one_selects() {

        // GIVEN
        Class<?> testClass = JobWithoutSql.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();

    }

    @Test
    void should_report_an_n_plus_one_select_executed_by_a_spring_batch_step() {

        // GIVEN
        Class<?> testClass = JobWithNPlusOneSelect.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("Same SELECT types with different parameter values");

    }

    @Test
    void should_not_report_the_selects_of_the_spring_batch_metadata_if_another_table_is_ignored() {

        // GIVEN
        Class<?> testClass = JobWithIgnoredTable.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();

    }

}
