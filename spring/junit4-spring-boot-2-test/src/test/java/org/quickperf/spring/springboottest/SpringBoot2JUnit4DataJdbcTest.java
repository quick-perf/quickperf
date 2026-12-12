/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.spring.springboottest.datajdbctest.ExpectSelectWithDataJdbc;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBoot2JUnit4DataJdbcTest {

    @Test
    public void should_detect_select_with_datajdbctest() {

       // GIVEN
        Class<?> testClass = ExpectSelectWithDataJdbc.class;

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
