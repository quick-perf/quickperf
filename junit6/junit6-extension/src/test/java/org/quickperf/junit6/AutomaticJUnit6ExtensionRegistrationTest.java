/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit6;

import org.junit.jupiter.api.Test;
import org.quickperf.annotation.ExpectMaxExecutionTime;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

class AutomaticJUnit6ExtensionRegistrationTest {

    static class TestClassNotAnnotatedWithQuickPerfTest {

        @ExpectMaxExecutionTime(milliSeconds = 10)
        @Test
        public void test_during_about_200_ms() throws InterruptedException {
            Thread.sleep(200);
        }

    }

    @Test
    void the_extension_should_be_registered_with_the_autodetection_of_extensions() {

        // GIVEN
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(TestClassNotAnnotatedWithQuickPerfTest.class
                , Collections.singletonMap("junit.jupiter.extensions.autodetection.enabled", "true"));

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();
        assertThat(jUnit5TestsResult.getErrorReport()).contains("a performance-related property is not respected");

    }

    @Test
    void the_extension_should_not_be_registered_without_the_autodetection_of_extensions() {

        // GIVEN
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(TestClassNotAnnotatedWithQuickPerfTest.class);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isOne();

    }

}
