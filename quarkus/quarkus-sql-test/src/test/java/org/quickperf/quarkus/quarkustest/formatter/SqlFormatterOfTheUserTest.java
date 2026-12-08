/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.formatter;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.SqlFormatterOfTheTests;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

// org.quickperf.SqlFormatterOfTheTests formats the SQL statements of the QuickPerf messages
@DisableQuickPerf
public class SqlFormatterOfTheUserTest {

    @QuarkusTest
    public static class ExpectSelectFailing {

        @Inject
        PlayerService playerService;

        @ExpectSelect(1)
        @Test
        public void execute_two_selects_expecting_one() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    @Test
    public void should_format_the_sql_statements_with_the_sql_formatter_of_the_user() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectFailing.class);
        assertThat(result.getFailureOf("execute_two_selects_expecting_one")).contains(SqlFormatterOfTheTests.MARK);
    }

}
