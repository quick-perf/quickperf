/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.service;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

@DisableQuickPerf
public class ExpectSelectInServiceTest {

    @QuarkusTest
    public static class ExpectSelectInService {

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
    public void should_fail_if_the_number_of_select_statements_is_not_equal_to_the_number_expected() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectInService.class);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("execute_two_selects_expecting_one"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>");
    }

    @Test
    public void should_pass_if_the_number_of_select_statements_is_the_number_expected() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectInService.class);
        assertThat(result.isSuccessful("execute_two_selects_expecting_two")).as(result.toString()).isTrue();
    }

}
