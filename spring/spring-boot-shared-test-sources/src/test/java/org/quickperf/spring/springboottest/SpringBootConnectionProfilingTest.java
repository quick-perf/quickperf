/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.service.SpringDbConnectionProfiling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;

class SpringBootConnectionProfilingTest {

    @Test
    void should_start_the_stack_trace_of_a_data_source_call_with_the_data_source_proxy() throws IOException {

        // GIVEN
        Class<?> testClass = SpringDbConnectionProfiling.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();

        String profilingResult = readContentOf(SpringDbConnectionProfiling.DB_PROFILING_FILE_PATH);

        // The CGLIB proxy of the DataSource calls the QuickPerf interceptor through three Spring AOP elements from
        // Spring 5.2 to 6.1 (Spring Boot 3.2), and through two before Spring 5.2 and from Spring 6.2 (Spring Boot 4).
        assertThat(profilingResult.replaceAll("connection .* -", "connection id -"))
                .startsWith("connection id - javax.sql.DataSource.getConnection()" + System.lineSeparator()
                          + "\tcom.zaxxer.hikari.HikariDataSource$$SpringCGLIB$$"
                           );

    }

    private String readContentOf(String filePath) throws IOException {
        return Files.lines(Paths.get(filePath))
                .collect(joining(System.lineSeparator()));
    }

}
