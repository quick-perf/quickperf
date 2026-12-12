/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.spring.springboottest.jdbctest.ExpectSelectWithJdbc;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBoot2JUnit4JdbcTest {

    @Test
    public void should_detect_select_with_jdbctest() {

       // GIVEN
        Class<?> testClass = ExpectSelectWithJdbc.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testReport = printableResult.toString();
        assertThat(testReport)
                      .contains("You may think that <1> select statement was sent to the database")
                      .contains("But there are in fact <2>");

    }

}
