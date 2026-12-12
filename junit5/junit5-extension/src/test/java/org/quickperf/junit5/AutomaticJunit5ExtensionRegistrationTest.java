/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5;

import org.junit.jupiter.api.Test;
import org.quickperf.annotation.ExpectMaxExecutionTime;

import static org.assertj.core.api.Assertions.assertThat;

public class AutomaticJunit5ExtensionRegistrationTest {

    public static class TestClassNotAnnotatedWithQuickPerfTest {

        @ExpectMaxExecutionTime(milliSeconds = 100)
        @Test
        public void test_during_about_one_second() throws InterruptedException {
            Thread.sleep(1_000L);
        }

    }

    @Test public void
    quick_perf_extension_should_be_automatically_registered_because_automatic_extension_registration_is_enabled_in_junit_platform_properties_file() {

        // GIVEN
        Class<?> testClass = TestClassNotAnnotatedWithQuickPerfTest.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5Tests.JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

    }

}
