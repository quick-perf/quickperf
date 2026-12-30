/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring;

import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.quickperf.jvm.JVM;
import org.quickperf.spring.webrequest.WebRequests;
import org.quickperf.spring.webrequest.WebRequestsWithALazyDataSourceAroundAQuickPerfProxy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assume.assumeTrue;

public class Spring4WebRequestJunit4Test {

    @Before
    public void assume_that_the_jvm_is_older_than_java_16() {
        assumeTrue(JVM.INSTANCE.version.isLessThanTo16());
    }

    @Test
    public void should_tell_apart_the_web_requests() {

        // WHEN
        PrintableResult testResult = PrintableResult.testResult(WebRequests.class);

        // THEN
        assertThatOnlyTheLoopFails(testResult);

    }

    @Test
    public void should_tell_apart_the_web_requests_with_a_datasource_bean_delegating_to_a_quickperf_proxy() {

        // WHEN
        PrintableResult testResult = PrintableResult.testResult(WebRequestsWithALazyDataSourceAroundAQuickPerfProxy.class);

        // THEN
        assertThatOnlyTheLoopFails(testResult);

    }

    private static void assertThatOnlyTheLoopFails(PrintableResult testResult) {
        assertThat(testResult.failureCount()).as(testResult.toString()).isOne();
        assertThat(testResult.toString())
                .contains("a_loop_in_one_web_request")
                .contains("2 times: insert into Team");
    }

}
