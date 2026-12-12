/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.jvm.JVM;
import org.quickperf.spring.beanPostProcessor.BeanPostProcessorWithDataSourceDependency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assume.assumeTrue;

public class Spring3BeanPostProcessorWithDataSourceDependencyJunit4Test {

    @Test
    public void should_fail_if_select_number_is_different_from_expected_even_when_other_bean_post_processor_depends_on_datasource() {

        assumeTrue(JVM.INSTANCE.version.isLessThanTo16());

        // GIVEN
        Class<?> testClass = BeanPostProcessorWithDataSourceDependency.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testReport = printableResult.toString();
        assertThat(testReport)
                      .contains("You may think that <2> select statements were sent to the database")
                      .contains("But there is in fact <1>");

    }

}
