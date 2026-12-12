/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.beanPostProcessor.BeanPostProcessorWithDataSourceDependency;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootBeanPostProcessorWithDataSourceDependencyTest {

    @Test
    void should_fail_if_select_number_is_different_from_expected_even_when_other_bean_post_processor_depends_on_datasource() {

        // GIVEN
        Class<?> testClass = BeanPostProcessorWithDataSourceDependency.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport)
                      .contains("You may think that <2> select statements were sent to the database")
                      .contains("But there is in fact <1>");

    }

}
