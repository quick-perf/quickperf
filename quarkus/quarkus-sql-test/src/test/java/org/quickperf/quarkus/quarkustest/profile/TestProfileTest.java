/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.profile;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisableQuickPerf
public class TestProfileTest {

    public static class OtherProfile implements QuarkusTestProfile {

        @Override
        public Map<String, String> getConfigOverrides() {
            return Collections.singletonMap("quickperf.test.profile", "other");
        }

    }

    // A test profile: Quarkus builds and starts the application again, with new data sources
    @QuarkusTest
    @TestProfile(OtherProfile.class)
    public static class ExpectSelectWithATestProfile {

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
    public void should_record_the_sql_statements_of_an_application_started_with_a_test_profile() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectWithATestProfile.class);
        assertThat(result.isSuccessful("execute_two_selects_expecting_two")).as(result.toString()).isTrue();
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("execute_two_selects_expecting_one"))
                .contains("[PERF] You may think that <1> select statement was sent to the database");
    }

}
