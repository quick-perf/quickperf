/*
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 *
 * Copyright 2019-2022 the original author or authors.
 */
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.quickperf.SystemProperties;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.junit5.QuickPerfTest;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.spring.springboottest.dto.PlayerWithTeamName;
import org.quickperf.spring.springboottest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// quick-perf-junit5 executes a test with a JVM annotation in a dedicated JVM, which loads the Spring context again.
// quick-perf-junit6 does not execute the JVM annotations.
class SpringBootNewJvmJunit5Test {

    @QuickPerfTest
    @SpringBootTest(classes = {FootballApplication.class})
    public static class NPlusOneSelectInANewJvm {

        @Autowired
        private PlayerService playerService;

        @HeapSize(value = 256, unit = AllocationUnit.MEGA_BYTE)
        @ExpectSelect(1)
        @Test
        void should_find_all_players_with_team_name() {

            assertThat(SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()).as("executed in a new JVM").isTrue();

            List<PlayerWithTeamName> playersWithTeamName = playerService.findPlayersWithTeamName();

            assertThat(playersWithTeamName).hasSize(2);

        }

    }

    @Test
    void should_fail_if_select_number_is_greater_than_expected_in_a_new_jvm() {

        // GIVEN
        Class<?> testClass = NPlusOneSelectInANewJvm.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport)
                      .contains("You may think that <1> select statement was sent to the database")
                      .contains("But there are in fact <3>")
                      .contains("Perhaps you are facing an N+1 select issue");

    }

}
