/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.junit5.QuickPerfTest;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

// @QuickPerfTest of quick-perf-junit5 (profile quarkus-junit5; the profile quarkus-junit6 has the same test with the
// annotation of quick-perf-junit6) with the autodetection of the JUnit extensions, which Quarkus enables: it already
// registers the QuickPerf extension, before QuarkusTestExtension. @QuickPerfTest, before or after @QuarkusTest, then
// registers no second extension, and the annotations are checked once: both scenarios check that. Without the
// autodetection, the order of the annotations matters: see QuickPerfTestWithoutAutodetectionTest
@DisableQuickPerf
public class QuickPerfTestAnnotationTest {

    private static final String PERF_ISSUE = "[PERF] You may think that <1> select statement was sent to the database";

    @QuickPerfTest
    @QuarkusTest
    public static class QuickPerfTestBeforeQuarkusTest {

        @Inject
        PlayerService playerService;

        @ExpectSelect(2)
        @Test
        public void execute_two_selects_expecting_two() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectSelect(1)
        @Test
        public void execute_two_selects_expecting_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    @QuarkusTest
    @QuickPerfTest
    public static class QuickPerfTestAfterQuarkusTest {

        @Inject
        PlayerService playerService;

        @ExpectSelect(2)
        @Test
        public void execute_two_selects_expecting_two() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectSelect(1)
        @Test
        public void execute_two_selects_expecting_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    @Test
    public void should_check_the_annotations_once_with_quick_perf_test_before_quarkus_test() {
        assertThatTheAnnotationsAreCheckedOnce(QuarkusScenarios.run(QuickPerfTestBeforeQuarkusTest.class));
    }

    @Test
    public void should_check_the_annotations_once_with_quick_perf_test_after_quarkus_test() {
        assertThatTheAnnotationsAreCheckedOnce(QuarkusScenarios.run(QuickPerfTestAfterQuarkusTest.class));
    }

    private static void assertThatTheAnnotationsAreCheckedOnce(ScenarioResult result) {
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.isSuccessful("execute_two_selects_expecting_two")).as(result.toString()).isTrue();
        String failure = result.getFailureOf("execute_two_selects_expecting_one");
        assertThat(failure).contains("But there are in fact <2>");
        assertThat(occurrencesIn(failure, PERF_ISSUE)).as(failure).isEqualTo(1);
    }

    private static int occurrencesIn(String text, String fragment) {
        int occurrences = 0;
        for (int index = text.indexOf(fragment); index >= 0; index = text.indexOf(fragment, index + 1)) {
            occurrences++;
        }
        return occurrences;
    }

}
