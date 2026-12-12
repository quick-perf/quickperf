/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.spring.springboottest.datajpatest.DetectionOfNPlusOneSelectWithDataJpa;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBoot1Junit4DataJpaTest {

    @Test
    public void should_detect_select_with_datajpatest() {

        // GIVEN
        Class<?> testClass = DetectionOfNPlusOneSelectWithDataJpa.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testReport = printableResult.toString();
        assertThat(testReport)
                      .contains("You may think that <1> select statement was sent to the database")
                      .contains("Perhaps you are facing an N+1 select issue");

    }

}
