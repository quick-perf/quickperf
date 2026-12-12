/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.spring.springboottest.controller.DetectionOfNPlusOneSelectInWebService;
import org.quickperf.spring.springboottest.service.DetectionOfNPlusOneSelectInServiceWithExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

public class SpringBootExpectSelectJunit4Test {

    @Test
    public void should_fail_if_select_number_is_greater_than_expected_from_web_service() {

        // GIVEN
        Class<?> testClass = DetectionOfNPlusOneSelectInWebService.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testReport = printableResult.toString();
        assertThat(testReport)
                      .contains("You may think that <1> select statement was sent to the database")
                      .contains("Perhaps you are facing an N+1 select issue")
                      .contains("With Hibernate, you may fix it by")
                      .contains("With Spring Data JPA, you may fix it by");

    }

    @Test
    public void should_fail_if_select_number_is_greater_than_expected_from_spring_service() {

        // GIVEN
        Class<?> testClass = DetectionOfNPlusOneSelectInServiceWithExpectSelect.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                      .contains("You may think that <1> select statement was sent to the database")
                      .contains("Perhaps you are facing an N+1 select issue")
                      .contains("With Hibernate, you may fix it by")
                      .contains("With Spring Data JPA, you may fix it by");

    }

}
