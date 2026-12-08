/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.sqlannotation;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

// PlayerService executes two select statements
@DisableQuickPerf
public class DisableQuickPerfTest {

    @QuarkusTest
    public static class QuickPerfDisabledOnAMethod {

        @Inject
        PlayerService playerService;

        @Inject
        AgroalDataSource dataSource;

        @ExpectSelect(1)
        @Test
        public void execute_two_selects_expecting_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @DisableQuickPerf
        @ExpectSelect(1)
        @Test
        public void execute_two_selects_expecting_one_with_quickperf_disabled() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        // org.quickperf.QuickPerfConfiguration applies @ExpectMaxDelete(0) to each test: this test fails. It shows that
        // the next one passes because @DisableQuickPerf also disables the global annotations
        @Test
        public void execute_a_delete_statement() throws SQLException {
            executeADeleteStatement();
        }

        @DisableQuickPerf
        @Test
        public void execute_a_delete_statement_with_quickperf_disabled() throws SQLException {
            executeADeleteStatement();
        }

        // Deletes no row
        private void executeADeleteStatement() throws SQLException {
            try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
                statement.executeUpdate("delete from player where id = -1");
            }
        }

    }

    @DisableQuickPerf
    @QuarkusTest
    public static class QuickPerfDisabledOnTheClass {

        @Inject
        PlayerService playerService;

        @ExpectSelect(1)
        @Test
        public void execute_two_selects_expecting_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    @Test
    public void should_verify_the_quickperf_annotations_of_a_method_not_disabling_quickperf() {
        ScenarioResult result = QuarkusScenarios.run(QuickPerfDisabledOnAMethod.class);
        assertThat(result.getFailureOf("execute_two_selects_expecting_one"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>...");
    }

    @Test
    public void should_not_verify_the_quickperf_annotations_of_a_method_disabling_quickperf() {
        ScenarioResult result = QuarkusScenarios.run(QuickPerfDisabledOnAMethod.class);
        assertThat(result.isSuccessful("execute_two_selects_expecting_one_with_quickperf_disabled"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_verify_the_global_annotations_of_a_method_not_disabling_quickperf() {
        ScenarioResult result = QuarkusScenarios.run(QuickPerfDisabledOnAMethod.class);
        assertThat(result.getFailureOf("execute_a_delete_statement"))
                .contains("[PERF] You may think that at most <0> delete statement was sent to the database")
                .contains("But there is in fact <1>...");
    }

    @Test
    public void should_not_apply_the_global_annotations_to_a_method_disabling_quickperf() {
        ScenarioResult result = QuarkusScenarios.run(QuickPerfDisabledOnAMethod.class);
        assertThat(result.isSuccessful("execute_a_delete_statement_with_quickperf_disabled"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_only_the_tests_not_disabling_quickperf() {
        ScenarioResult result = QuarkusScenarios.run(QuickPerfDisabledOnAMethod.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
    }

    @Test
    public void should_not_verify_the_quickperf_annotations_of_a_class_disabling_quickperf() {
        ScenarioResult result = QuarkusScenarios.run(QuickPerfDisabledOnTheClass.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(1);
        assertThat(result.isSuccessful("execute_two_selects_expecting_one")).as(result.toString()).isTrue();
    }

}
