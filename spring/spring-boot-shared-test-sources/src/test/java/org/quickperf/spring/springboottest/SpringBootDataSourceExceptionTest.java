/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.datasourceexception.SqlExceptionOfDataSource;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootDataSourceExceptionTest {

    @Test
    void should_fail_with_the_sql_exception_of_a_datasource_bean_refusing_the_connection() {

        // GIVEN
        Class<?> testClass = SqlExceptionOfDataSource.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        // The SQLException follows "=>": it is the exception of the failure, not the cause of another one.
        assertThat(errorReport)
                      .contains("=> java.sql.SQLException: Connection refused")
                      .doesNotContain("UndeclaredThrowableException")
                      .doesNotContain("InvocationTargetException");

    }

}
