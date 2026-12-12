/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5.jvm.issue;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.junit5.QuickPerfTest;
import org.quickperf.jvm.annotations.JvmOptions;

import static org.assertj.core.api.Assertions.assertThat;

public class ClassPathJarThresholdTest {

    @QuickPerfTest
    static class ClassUnderTest {

        @JvmOptions(value = "-Dquickperf.classPathJarThreshold=1")
        @Test
        public void a_test() {
        }

    }

    @Test public void
    should_not_fail_when_using_jar_class_path() {

        // GIVEN
        Class<?> testClass = ClassUnderTest.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isZero();

    }

}
