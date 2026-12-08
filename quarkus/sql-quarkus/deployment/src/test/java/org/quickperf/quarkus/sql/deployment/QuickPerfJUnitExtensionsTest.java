/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.quarkus.sql.deployment.AgroalPoolTest.dependency;

public class QuickPerfJUnitExtensionsTest {

    @Test
    public void should_not_warn_with_quick_perf_junit5() {
        assertThat(QuickPerfJUnitExtensions.warningFor(Collections.singletonList(
                dependency("org.quickperf", "quick-perf-junit5", "1.1.0")))).isNull();
    }

    @Test
    public void should_not_warn_with_quick_perf_junit6() {
        assertThat(QuickPerfJUnitExtensions.warningFor(Collections.singletonList(
                dependency("org.quickperf", "quick-perf-junit6", "1.1.0")))).isNull();
    }

    @Test
    public void should_warn_without_quickperf_junit_extension() {
        String warning = QuickPerfJUnitExtensions.warningFor(Collections.singletonList(
                dependency("org.quickperf", "quick-perf-sql-annotations", "1.1.0")));
        assertThat(warning).contains("no QuickPerf JUnit extension")
                           .contains("org.quickperf:quick-perf-junit6")
                           .contains("org.quickperf:quick-perf-junit5");
    }

    @Test
    public void should_warn_with_both_quickperf_junit_extensions() {
        String warning = QuickPerfJUnitExtensions.warningFor(Arrays.asList(
                dependency("org.quickperf", "quick-perf-junit5", "1.1.0")
              , dependency("org.quickperf", "quick-perf-junit6", "1.1.0")));
        assertThat(warning).contains("Both quick-perf-junit5 and quick-perf-junit6 are on the class path")
                           .contains("junit.jupiter.extensions.autodetection.exclude=org.quickperf.junit5.*");
    }

}
