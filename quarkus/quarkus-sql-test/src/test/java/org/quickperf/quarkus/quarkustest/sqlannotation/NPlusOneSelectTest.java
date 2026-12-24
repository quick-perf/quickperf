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
import org.quickperf.sql.annotation.DisableSameSelectTypesWithDifferentParamValues;
import org.quickperf.sql.annotation.ExpectNoNPlusOneSelects;
import org.quickperf.sql.annotation.ExpectSelect;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

// NPlusOneSelectService executes an N+1 select: three select statements, two of them selecting a team by its id
@DisableQuickPerf
public class NPlusOneSelectTest {

    private static final String N_PLUS_ONE_SELECT_HINT = "Perhaps you are facing an N+1 select issue";

    // The hint is given when Hibernate is on the class path
    private static final String HIBERNATE_HINT = "With Hibernate, you may fix it by using JOIN FETCH";

    private static final String QUARKUS_HINT = "With Quarkus, you can write the JOIN FETCH in a Panache query";

    @QuarkusTest
    public static class NPlusOneSelect {

        @Inject
        NPlusOneSelectService nPlusOneSelectService;

        @Inject
        PlayerService playerService;

        @ExpectSelect(3)
        @Test
        public void execute_an_n_plus_one_select_in_a_service_expecting_three_selects() {
            assertThat(nPlusOneSelectService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectSelect(1)
        @Test
        public void execute_an_n_plus_one_select_in_a_service_expecting_one_select() {
            assertThat(nPlusOneSelectService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectNoNPlusOneSelects
        @Test
        public void execute_an_n_plus_one_select_in_a_service_expecting_no_n_plus_one_select() {
            assertThat(nPlusOneSelectService.findPlayersWithTeamName()).hasSize(2);
        }

        // The deprecated name of @ExpectNoNPlusOneSelects
        @SuppressWarnings("deprecation")
        @DisableSameSelectTypesWithDifferentParamValues
        @Test
        public void execute_an_n_plus_one_select_in_a_service_disabling_same_select_types_with_different_param_values() {
            assertThat(nPlusOneSelectService.findPlayersWithTeamName()).hasSize(2);
        }

        // Hibernate selects the teams of the players with one select statement (Quarkus sets a default batch size)
        @ExpectNoNPlusOneSelects
        @Test
        public void select_the_teams_of_the_players_in_one_batch_expecting_no_n_plus_one_select() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectSelect(3)
        @Test
        public void call_an_endpoint_executing_an_n_plus_one_select_expecting_three_selects() {
            given().when().get(NPlusOneSelectResource.PATH).then().statusCode(200);
        }

        @ExpectSelect(1)
        @Test
        public void call_an_endpoint_executing_an_n_plus_one_select_expecting_one_select() {
            given().when().get(NPlusOneSelectResource.PATH).then().statusCode(200);
        }

        @ExpectNoNPlusOneSelects
        @Test
        public void call_an_endpoint_executing_an_n_plus_one_select_expecting_no_n_plus_one_select() {
            given().when().get(NPlusOneSelectResource.PATH).then().statusCode(200);
        }

    }

    @Test
    public void should_give_the_n_plus_one_select_hint_if_there_are_more_select_statements_than_expected() {
        ScenarioResult result = QuarkusScenarios.run(NPlusOneSelect.class);
        assertThat(result.isSuccessful("execute_an_n_plus_one_select_in_a_service_expecting_three_selects"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("execute_an_n_plus_one_select_in_a_service_expecting_one_select"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <3>...")
                .contains("You may have even more select statements with production data.")
                .contains(N_PLUS_ONE_SELECT_HINT)
                .contains(HIBERNATE_HINT)
                .contains(QUARKUS_HINT)
                .doesNotContain("With Spring Data JPA");
    }

    @Test
    public void should_fail_if_the_same_select_statement_is_executed_with_different_parameter_values() {
        ScenarioResult result = QuarkusScenarios.run(NPlusOneSelect.class);
        assertThat(result.getFailureOf("execute_an_n_plus_one_select_in_a_service_expecting_no_n_plus_one_select"))
                .contains("[PERF] Same SELECT types with different parameter values")
                .contains(N_PLUS_ONE_SELECT_HINT)
                .contains(HIBERNATE_HINT)
                .contains(QUARKUS_HINT);
    }

    @Test
    public void should_fail_with_the_deprecated_annotation_disabling_same_select_types_with_different_param_values() {
        ScenarioResult result = QuarkusScenarios.run(NPlusOneSelect.class);
        assertThat(result.getFailureOf(
                "execute_an_n_plus_one_select_in_a_service_disabling_same_select_types_with_different_param_values"))
                .contains("[PERF] Same SELECT types with different parameter values")
                .contains(N_PLUS_ONE_SELECT_HINT)
                .contains(HIBERNATE_HINT)
                .contains(QUARKUS_HINT);
    }

    @Test
    public void should_not_report_an_n_plus_one_select_if_hibernate_selects_the_associations_in_one_batch() {
        ScenarioResult result = QuarkusScenarios.run(NPlusOneSelect.class);
        assertThat(result.isSuccessful("select_the_teams_of_the_players_in_one_batch_expecting_no_n_plus_one_select"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_detect_an_n_plus_one_select_executed_by_a_thread_of_the_http_server() {
        ScenarioResult result = QuarkusScenarios.run(NPlusOneSelect.class);
        assertThat(result.isSuccessful("call_an_endpoint_executing_an_n_plus_one_select_expecting_three_selects"))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf("call_an_endpoint_executing_an_n_plus_one_select_expecting_one_select"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <3>...")
                .contains(N_PLUS_ONE_SELECT_HINT)
                .contains(HIBERNATE_HINT)
                .contains(QUARKUS_HINT);
        assertThat(result.getFailureOf("call_an_endpoint_executing_an_n_plus_one_select_expecting_no_n_plus_one_select"))
                .contains("[PERF] Same SELECT types with different parameter values")
                .contains(N_PLUS_ONE_SELECT_HINT);
    }

    @Test
    public void should_fail_only_the_tests_expecting_no_n_plus_one_select_or_one_select() {
        ScenarioResult result = QuarkusScenarios.run(NPlusOneSelect.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(8);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(5);
    }

}
