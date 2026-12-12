/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.spring.springboottest.datasourcedelegation.QueryCountingWithDelegatingDataSource;
import org.quickperf.spring.springboottest.datasourcedelegation.QueryCountingWithIndependentDataSources;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBoot1DataSourceDelegationJunit4Test {

    // Each test class holds one method expecting the right number of selects and one expecting a
    // wrong number. A single failure carrying the recorded number means both ran as intended.
    @Test
    public void should_count_a_select_once_when_a_datasource_bean_delegates_to_another_datasource_bean() {

        // GIVEN
        Class<?> testClass = QueryCountingWithDelegatingDataSource.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testReport = printableResult.toString();
        assertThat(testReport)
                      .contains("You may think that <2> select statements were sent to the database")
                      .contains("But there is in fact <1>");

    }

    @Test
    public void should_count_the_selects_of_each_datasource_bean_when_they_do_not_delegate() {

        // GIVEN
        Class<?> testClass = QueryCountingWithIndependentDataSources.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testReport = printableResult.toString();
        assertThat(testReport)
                      .contains("You may think that <3> select statements were sent to the database")
                      .contains("But there are in fact <2>");

    }

}
