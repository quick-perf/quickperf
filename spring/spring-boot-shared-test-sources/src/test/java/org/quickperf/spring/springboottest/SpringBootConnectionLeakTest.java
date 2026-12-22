/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.connectionleak.ConnectionNeverClosedBeforeAnAbortInAfterEach;
import org.quickperf.spring.springboottest.connectionleak.ConnectionNeverClosedWithoutTheQuickPerfListener;
import org.quickperf.spring.springboottest.connectionleak.ConnectionObtainedLateByHibernate;
import org.quickperf.spring.springboottest.connectionleak.ConnectionOfAnAbortedDynamicTest;
import org.quickperf.spring.springboottest.connectionleak.ConnectionsNeverClosed;
import org.quickperf.spring.springboottest.connectionleak.ConnectionsOpenUntilTheEndOfTheTestTransaction;

import static org.assertj.core.api.Assertions.assertThat;

class SpringBootConnectionLeakTest {

    @Test
    void should_not_report_a_connection_that_spring_closes_at_the_end_of_the_test_transaction() {

        // GIVEN
        Class<?> testClass = ConnectionsOpenUntilTheEndOfTheTestTransaction.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isEqualTo(2);

    }

    @Test
    void should_not_report_a_connection_that_hibernate_obtains_late() {

        // GIVEN
        Class<?> testClass = ConnectionObtainedLateByHibernate.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();

    }

    @Test
    void should_report_a_connection_never_closed() {

        // GIVEN
        Class<?> testClass = ConnectionsNeverClosed.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isEqualTo(2);

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("[PERF] Database connection leak");

    }

    @Test
    void should_report_a_connection_never_closed_without_the_quick_perf_test_execution_listener() {

        // GIVEN
        Class<?> testClass = ConnectionNeverClosedWithoutTheQuickPerfListener.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("[PERF] Database connection leak");

    }

    @Test
    void should_report_a_connection_never_closed_if_the_test_is_aborted_after_its_test_method() {

        // GIVEN
        Class<?> testClass = ConnectionNeverClosedBeforeAnAbortInAfterEach.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("[PERF] Database connection leak");

    }

    @Test
    void should_not_report_the_connection_of_an_aborted_dynamic_test() {

        // GIVEN
        Class<?> testClass = ConnectionOfAnAbortedDynamicTest.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfAbortedTests()).isOne();

    }

}
