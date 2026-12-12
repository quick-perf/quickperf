/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.jvm.JVM;
import org.quickperf.spring.datasourceexception.SqlExceptionOfDataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assume.assumeTrue;

public class Spring3DataSourceExceptionJunit4Test {

    @Test
    public void should_fail_with_the_sql_exception_of_a_datasource_bean_refusing_the_connection() {

        assumeTrue(JVM.INSTANCE.version.isLessThanTo16());

        // GIVEN
        Class<?> testClass = SqlExceptionOfDataSource.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testReport = printableResult.toString();
        // The SQLException starts a line: it is the exception of the failure, not the cause of another one.
        assertThat(testReport)
                      .contains(System.lineSeparator() + "java.sql.SQLException: Connection refused")
                      .doesNotContain("UndeclaredThrowableException")
                      .doesNotContain("InvocationTargetException");

    }

}
