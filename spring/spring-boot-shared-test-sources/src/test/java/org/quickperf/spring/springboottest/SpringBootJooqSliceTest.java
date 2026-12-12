/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.jooqtest.ExpectSelectWithJooq;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootJooqSliceTest {

    @Test
    void should_detect_select_with_jooq_test() {

        // GIVEN
        Class<?> testClass = ExpectSelectWithJooq.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        // Without the proxy of the DataSource, the test would also fail, with no select recorded
        assertThat(errorReport)
                      .contains("You may think that <1> select statement was sent to the database")
                      .contains("But there are in fact <2>");

    }

}
