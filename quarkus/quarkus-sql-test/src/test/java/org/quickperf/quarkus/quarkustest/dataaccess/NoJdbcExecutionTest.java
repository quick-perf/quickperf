/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

// A test executing no SQL statement. The application executes some at startup (DatabaseInitialization,
// PoolOfTheApplication, the Flyway migration), none of them counted. When a test fails, the message of QuickPerf also
// explains why it may detect no SQL execution, with a text specific to Quarkus, not asserted here
@DisableQuickPerf
public class NoJdbcExecutionTest {

    @QuarkusTest
    public static class ExpectSelectWithoutJdbcExecution {

        @ExpectSelect(0)
        @Test
        public void execute_no_sql_statement_expecting_no_select() {
            assertThat(aPlayerWithTeamName()).isEqualTo("Player 1 of Team 1");
        }

        @ExpectSelect(1)
        @Test
        public void execute_no_sql_statement_expecting_one_select() {
            assertThat(aPlayerWithTeamName()).isEqualTo("Player 1 of Team 1");
        }

        private static String aPlayerWithTeamName() {
            return String.join(" of ", "Player 1", "Team 1");
        }

    }

    @Test
    public void should_pass_if_no_select_is_expected_and_no_sql_statement_is_executed() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithoutJdbcExecution.class);
        assertThat(result.isSuccessful("execute_no_sql_statement_expecting_no_select")).as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_if_a_select_is_expected_and_no_sql_statement_is_executed() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithoutJdbcExecution.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("execute_no_sql_statement_expecting_one_select"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there is in fact <0>...");
    }

}
