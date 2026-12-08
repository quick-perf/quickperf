/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.jpa.entity.Player;
import org.quickperf.sql.annotation.ExpectSelect;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Hibernate ORM with Panache: the repository pattern (PlayerRepository) and the active record pattern (TeamRecord),
// whose static methods Quarkus implements at build time
@DisableQuickPerf
public class PanacheTest {

    @QuarkusTest
    public static class ExpectSelectWithPanache {

        @Inject
        PlayerRepository playerRepository;

        @ExpectSelect(1)
        @Test
        public void count_the_players_with_a_repository_expecting_one_select() {
            assertThat(playerRepository.count()).isEqualTo(2);
        }

        // One select for the players, and one for their teams (eager association, batch fetching)
        @ExpectSelect(1)
        @Test
        public void list_the_players_and_their_team_with_a_repository_expecting_one_select() {
            List<Player> players = playerRepository.listAll();
            assertThat(players).hasSize(2);
            assertThat(players.get(0).team.name).startsWith("Team");
        }

        @ExpectSelect(1)
        @Test
        public void find_a_team_with_an_active_record_entity_expecting_one_select() {
            TeamRecord team = TeamRecord.findById(1L);
            assertThat(team.name).isEqualTo("Team 1");
        }

        @ExpectSelect(0)
        @Test
        public void find_a_team_with_an_active_record_entity_expecting_no_select() {
            TeamRecord team = TeamRecord.findById(1L);
            assertThat(team.name).isEqualTo("Team 1");
        }

    }

    @Test
    public void should_count_the_select_of_a_panache_repository() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithPanache.class);
        assertThat(result.isSuccessful("count_the_players_with_a_repository_expecting_one_select"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_if_a_panache_repository_executes_more_selects_than_expected() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithPanache.class);
        assertThat(result.getFailureOf("list_the_players_and_their_team_with_a_repository_expecting_one_select"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>...");
    }

    @Test
    public void should_count_the_select_of_a_panache_active_record_entity() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithPanache.class);
        assertThat(result.isSuccessful("find_a_team_with_an_active_record_entity_expecting_one_select"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_if_a_panache_active_record_entity_executes_more_selects_than_expected() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithPanache.class);
        assertThat(result.getFailureOf("find_a_team_with_an_active_record_entity_expecting_no_select"))
                .contains("[PERF] You may think that <0> select statement was sent to the database")
                .contains("But there is in fact <1>...");
    }

    @Test
    public void should_fail_only_the_panache_tests_expecting_a_wrong_number_of_selects() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithPanache.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
    }

}
