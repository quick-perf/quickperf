/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.service.DetectionOfNPlusOneSelectInServiceWithExpectMaxSelect;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootExpectMaxSelectJunit5Test {

    @Test
    void should_fail_if_select_number_is_greater_than_expected_max() {

        // GIVEN
        Class<?> testClass = DetectionOfNPlusOneSelectInServiceWithExpectMaxSelect.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport)
                      .contains("You may think that at most <1> select statement was sent to the database")
                      .contains("But there are in fact <3>...")
                      .contains("select")
                      .contains("Perhaps you are facing an N+1 select issue")
                      .contains("With Hibernate, you may fix it by")
                      .contains("With Spring Data JPA, you may fix it by");

    }

}
