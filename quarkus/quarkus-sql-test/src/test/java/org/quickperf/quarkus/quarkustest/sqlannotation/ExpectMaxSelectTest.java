/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.sqlannotation;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectMaxSelect;

import static org.assertj.core.api.Assertions.assertThat;

// PlayerService executes two select statements, NPlusOneSelectService three
@DisableQuickPerf
public class ExpectMaxSelectTest {

    @QuarkusTest
    public static class MaxSelectInAService {

        @Inject
        PlayerService playerService;

        @Inject
        NPlusOneSelectService nPlusOneSelectService;

        @ExpectMaxSelect(2)
        @Test
        public void execute_two_selects_expecting_at_most_two() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectMaxSelect(3)
        @Test
        public void execute_two_selects_expecting_at_most_three() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectMaxSelect(1)
        @Test
        public void execute_two_selects_expecting_at_most_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectMaxSelect(1)
        @Test
        public void execute_an_n_plus_one_select_expecting_at_most_one_select() {
            assertThat(nPlusOneSelectService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    @Test
    public void should_pass_if_the_number_of_select_statements_is_not_greater_than_the_max_expected() {
        ScenarioResult result = QuarkusScenarios.run(MaxSelectInAService.class);
        assertThat(result.isSuccessful("execute_two_selects_expecting_at_most_two")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("execute_two_selects_expecting_at_most_three")).as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_if_the_number_of_select_statements_is_greater_than_the_max_expected() {
        ScenarioResult result = QuarkusScenarios.run(MaxSelectInAService.class);
        assertThat(result.getFailureOf("execute_two_selects_expecting_at_most_one"))
                .contains("[PERF] You may think that at most <1> select statement was sent to the database")
                .contains("But there are in fact <2>...");
    }

    @Test
    public void should_give_the_n_plus_one_select_hint_if_there_are_more_select_statements_than_the_max_expected() {
        ScenarioResult result = QuarkusScenarios.run(MaxSelectInAService.class);
        assertThat(result.getFailureOf("execute_an_n_plus_one_select_expecting_at_most_one_select"))
                .contains("[PERF] You may think that at most <1> select statement was sent to the database")
                .contains("But there are in fact <3>...")
                .contains("Perhaps you are facing an N+1 select issue")
                .contains("With Hibernate, you may fix it by using JOIN FETCH");
    }

    @Test
    public void should_fail_only_the_tests_expecting_fewer_select_statements() {
        ScenarioResult result = QuarkusScenarios.run(MaxSelectInAService.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
    }

}
