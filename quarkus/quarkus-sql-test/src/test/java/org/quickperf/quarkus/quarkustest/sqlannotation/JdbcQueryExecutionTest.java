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
import org.quickperf.sql.annotation.ExpectJdbcQueryExecution;
import org.quickperf.sql.annotation.ExpectMaxJdbcQueryExecution;

import static org.assertj.core.api.Assertions.assertThat;

// The JDBC query executions of the select statements that Hibernate ORM sends: two for PlayerService, three for
// NPlusOneSelectService
@DisableQuickPerf
public class JdbcQueryExecutionTest {

    private static final String N_PLUS_ONE_SELECT_HINT = "Perhaps you are facing an N+1 select issue";

    @QuarkusTest
    public static class JdbcQueryExecutionsOfAService {

        @Inject
        PlayerService playerService;

        @Inject
        NPlusOneSelectService nPlusOneSelectService;

        @ExpectJdbcQueryExecution(2)
        @Test
        public void execute_two_jdbc_queries_expecting_two() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectJdbcQueryExecution(1)
        @Test
        public void execute_two_jdbc_queries_expecting_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectJdbcQueryExecution(3)
        @Test
        public void execute_two_jdbc_queries_expecting_three() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectJdbcQueryExecution(1)
        @Test
        public void execute_an_n_plus_one_select_expecting_one_jdbc_query() {
            assertThat(nPlusOneSelectService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectMaxJdbcQueryExecution(2)
        @Test
        public void execute_two_jdbc_queries_expecting_at_most_two() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectMaxJdbcQueryExecution(3)
        @Test
        public void execute_two_jdbc_queries_expecting_at_most_three() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectMaxJdbcQueryExecution(1)
        @Test
        public void execute_two_jdbc_queries_expecting_at_most_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectMaxJdbcQueryExecution(1)
        @Test
        public void execute_an_n_plus_one_select_expecting_at_most_one_jdbc_query() {
            assertThat(nPlusOneSelectService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    @Test
    public void should_pass_if_the_number_of_jdbc_query_executions_is_the_number_expected() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.isSuccessful("execute_two_jdbc_queries_expecting_two")).as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_if_the_number_of_jdbc_query_executions_is_greater_than_the_number_expected() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.getFailureOf("execute_two_jdbc_queries_expecting_one"))
                .contains("[PERF] You may think that there was <1> JDBC query execution (execute, executeQuery, executeBatch, ...)")
                .contains("But there are <2>...")
                .doesNotContain(N_PLUS_ONE_SELECT_HINT);
    }

    @Test
    public void should_fail_if_the_number_of_jdbc_query_executions_is_lower_than_the_number_expected() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.getFailureOf("execute_two_jdbc_queries_expecting_three"))
                .contains("[PERF] You may think that there were <3> JDBC query executions (execute, executeQuery, executeBatch, ...)")
                .contains("But there are <2>...");
    }

    @Test
    public void should_give_the_n_plus_one_select_hint_if_there_are_more_jdbc_query_executions_than_expected() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.getFailureOf("execute_an_n_plus_one_select_expecting_one_jdbc_query"))
                .contains("[PERF] You may think that there was <1> JDBC query execution (execute, executeQuery, executeBatch, ...)")
                .contains("But there are <3>...")
                .contains(N_PLUS_ONE_SELECT_HINT)
                .contains("With Hibernate, you may fix it by using JOIN FETCH");
    }

    @Test
    public void should_pass_if_the_number_of_jdbc_query_executions_is_not_greater_than_the_max_expected() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.isSuccessful("execute_two_jdbc_queries_expecting_at_most_two")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("execute_two_jdbc_queries_expecting_at_most_three")).as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_if_the_number_of_jdbc_query_executions_is_greater_than_the_max_expected() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.getFailureOf("execute_two_jdbc_queries_expecting_at_most_one"))
                .contains("[PERF] You may think that there was at most <1> JDBC query execution (execute, executeQuery, executeBatch, ...)")
                .contains("But there are <2>...")
                .doesNotContain(N_PLUS_ONE_SELECT_HINT);
    }

    @Test
    public void should_give_the_n_plus_one_select_hint_if_there_are_more_jdbc_query_executions_than_the_max_expected() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.getFailureOf("execute_an_n_plus_one_select_expecting_at_most_one_jdbc_query"))
                .contains("[PERF] You may think that there was at most <1> JDBC query execution (execute, executeQuery, executeBatch, ...)")
                .contains("But there are <3>...")
                .contains(N_PLUS_ONE_SELECT_HINT)
                .contains("With Hibernate, you may fix it by using JOIN FETCH");
    }

    @Test
    public void should_fail_only_the_tests_expecting_a_wrong_number_of_jdbc_query_executions() {
        ScenarioResult result = QuarkusScenarios.run(JdbcQueryExecutionsOfAService.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(8);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(5);
    }

}
