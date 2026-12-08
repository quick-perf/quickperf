/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

// PlayerService.findPlayersWithTeamName() executes two select statements
@DisableQuickPerf
public class NestedTestClassTest {

    @QuarkusTest
    public static class ScenarioWithNestedTestClasses {

        @Inject
        PlayerService playerService;

        @ExpectSelect(2)
        @Test
        public void execute_two_selects_expecting_two_in_the_enclosing_class() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectSelect(1)
        @Test
        public void execute_two_selects_expecting_one_in_the_enclosing_class() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @Nested
        public class NestedTestClass {

            @ExpectSelect(2)
            @Test
            public void execute_two_selects_expecting_two_in_a_nested_class() {
                assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
            }

            @ExpectSelect(1)
            @Test
            public void execute_two_selects_expecting_one_in_a_nested_class() {
                assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
            }

            @Nested
            public class NestedTestClassOfTheSecondLevel {

                @ExpectSelect(3)
                @Test
                public void execute_two_selects_expecting_three_in_a_nested_class_of_the_second_level() {
                    assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
                }

            }

        }

        // QuickPerf reads the annotations of the class declaring the test method, not of its enclosing classes
        @Nested
        @ExpectSelect(1)
        public class NestedTestClassWithAQuickPerfAnnotation {

            @Test
            public void execute_two_selects_with_the_annotation_of_the_nested_class_expecting_one() {
                assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
            }

            @ExpectSelect(2)
            @Test
            public void execute_two_selects_with_a_method_annotation_expecting_two() {
                assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
            }

        }

    }

    @Test
    public void should_check_the_quickperf_annotations_of_the_methods_of_nested_test_classes() {
        ScenarioResult result = QuarkusScenarios.run(ScenarioWithNestedTestClasses.class);
        assertThat(result.isSuccessful("execute_two_selects_expecting_two_in_a_nested_class"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("execute_two_selects_expecting_one_in_a_nested_class"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>");
    }

    @Test
    public void should_check_the_quickperf_annotations_of_a_nested_test_class_of_the_second_level() {
        ScenarioResult result = QuarkusScenarios.run(ScenarioWithNestedTestClasses.class);
        assertThat(result.getFailureOf("execute_two_selects_expecting_three_in_a_nested_class_of_the_second_level"))
                .contains("[PERF] You may think that <3> select statements were sent to the database")
                .contains("But there are in fact <2>");
    }

    @Test
    public void should_apply_the_quickperf_annotation_of_a_nested_test_class_to_its_methods() {
        ScenarioResult result = QuarkusScenarios.run(ScenarioWithNestedTestClasses.class);
        assertThat(result.getFailureOf("execute_two_selects_with_the_annotation_of_the_nested_class_expecting_one"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>");
        assertThat(result.isSuccessful("execute_two_selects_with_a_method_annotation_expecting_two"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_check_the_quickperf_annotations_of_the_methods_of_the_enclosing_test_class() {
        ScenarioResult result = QuarkusScenarios.run(ScenarioWithNestedTestClasses.class);
        assertThat(result.isSuccessful("execute_two_selects_expecting_two_in_the_enclosing_class"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("execute_two_selects_expecting_one_in_the_enclosing_class"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>");
    }

    @Test
    public void should_fail_only_the_tests_expecting_a_wrong_number_of_selects() {
        ScenarioResult result = QuarkusScenarios.run(ScenarioWithNestedTestClasses.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(7);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(4);
    }

}
