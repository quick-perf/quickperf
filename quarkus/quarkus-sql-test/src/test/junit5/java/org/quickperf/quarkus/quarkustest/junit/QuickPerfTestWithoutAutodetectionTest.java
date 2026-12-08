/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// @QuickPerfTest of quick-perf-junit5 (profile quarkus-junit5; the profile quarkus-junit6 has the same test with the
// annotation of quick-perf-junit6) without the autodetection of the JUnit extensions, as in a project whose own
// junit-platform.properties file, read in place of the one of Quarkus, does not enable it. Only @QuickPerfTest then
// registers QuickPerf, in the order of the extension annotations. QuarkusTestExtension executes the test method itself
// and skips the invocation: QuickPerf registered after it does not execute the test method, and must fail the tests
// whose performance properties it did not check.
@DisableQuickPerf
public class QuickPerfTestWithoutAutodetectionTest {

    private static final Map<String, String> WITHOUT_AUTODETECTION =
            Collections.singletonMap("junit.jupiter.extensions.autodetection.enabled", "false");

    // Not target/quarkus-scenarios.txt: continuous testing cannot disable the autodetection for a class
    private static final Path RESULT_FILE = Paths.get("target/quarkus-no-autodetection-scenarios.txt");

    private static final String PERF_ISSUE = "[PERF] You may think that <1> select statement was sent to the database";

    private static final String NOT_EXECUTED_THROUGH_QUICKPERF =
              "[QUICK PERF] The QuickPerf JUnit 5 extension (quick-perf-junit5) did not execute the test method, so it"
            + " checked no performance property: an extension registered before it executed or skipped the test"
            + " method itself.";

    private static final String REGISTER_QUICKPERF_FIRST =
              "Register QuickPerf first: declare @QuickPerfTest before the other extension annotations, or enable the"
            + " autodetection of extensions.";

    @Test
    public void should_check_the_annotations_with_quick_perf_test_before_quarkus_test() {
        ScenarioResult result =
                runWithoutAutodetection(QuickPerfTestBeforeQuarkusTestWithoutAutodetectionScenario.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.isSuccessful("execute_two_selects_expecting_two")).as(result.toString()).isTrue();
        String failure = result.getFailureOf("execute_two_selects_expecting_one");
        assertThat(failure).contains(PERF_ISSUE)
                           .contains("But there are in fact <2>")
                           .doesNotContain(NOT_EXECUTED_THROUGH_QUICKPERF);
    }

    @Test
    public void should_fail_the_tests_having_quickperf_annotations_with_quick_perf_test_after_quarkus_test() {
        ScenarioResult result =
                runWithoutAutodetection(QuickPerfTestAfterQuarkusTestWithoutAutodetectionScenario.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
        assertThatQuickPerfDidNotExecute(result.getFailureOf("execute_two_selects_expecting_two"));
        String failure = result.getFailureOf("execute_two_selects_expecting_one");
        assertThatQuickPerfDidNotExecute(failure);
        // QuickPerf recorded nothing
        assertThat(failure).doesNotContain(PERF_ISSUE);
        assertThat(result.isSuccessful("execute_two_selects_with_quickperf_disabled")).as(result.toString()).isTrue();
    }

    private static ScenarioResult runWithoutAutodetection(Class<?> scenarioClass) {
        return QuarkusScenarios.run(scenarioClass, WITHOUT_AUTODETECTION, RESULT_FILE);
    }

    private static void assertThatQuickPerfDidNotExecute(String failure) {
        assertThat(failure).contains("ExtensionConfigurationException")
                           .contains(NOT_EXECUTED_THROUGH_QUICKPERF)
                           .contains(REGISTER_QUICKPERF_FIRST);
    }

}
