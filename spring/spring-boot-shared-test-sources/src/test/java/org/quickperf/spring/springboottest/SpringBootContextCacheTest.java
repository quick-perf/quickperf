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
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.JUnit5Tests.JUnit5TestsResult;
import org.quickperf.spring.springboottest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.assertj.core.api.Assertions.assertThat;

// Without a JVM annotation, the QuickPerf extensions execute the tests in the JVM running JUnit: the test classes with
// the same Spring configuration share one ApplicationContext, through the context cache of the Spring TestContext
// Framework
class SpringBootContextCacheTest {

    private static final Set<ApplicationContext> APPLICATION_CONTEXTS = ConcurrentHashMap.newKeySet();

    @SpringBootGeneration.QuickPerfTest
    @SpringBootTest(classes = {FootballApplication.class})
    public static class FirstTestClass {

        @Autowired
        private ApplicationContext applicationContext;

        @Autowired
        private PlayerService playerService;

        // 1 select for the players, then 1 select for the team of each of the 2 players
        @ExpectSelect(3)
        @Test
        void should_find_all_players_with_team_name() {
            APPLICATION_CONTEXTS.add(applicationContext);
            playerService.findPlayersWithTeamName();
        }

    }

    @SpringBootGeneration.QuickPerfTest
    @SpringBootTest(classes = {FootballApplication.class})
    public static class SecondTestClass {

        @Autowired
        private ApplicationContext applicationContext;

        @Autowired
        private PlayerService playerService;

        @ExpectSelect(3)
        @Test
        void should_find_all_players_with_team_name() {
            APPLICATION_CONTEXTS.add(applicationContext);
            playerService.findPlayersWithTeamName();
        }

    }

    @Test
    void should_record_the_sql_of_two_test_classes_sharing_one_application_context() {

        // GIVEN
        APPLICATION_CONTEXTS.clear();
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(Collections.<String, String>emptyMap()
                                                           , FirstTestClass.class
                                                           , SecondTestClass.class);

        // WHEN
        JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).as(jUnit5TestsResult.getErrorReport()).isZero();
        assertThat(jUnit5TestsResult.getNumberOfSucceededTests()).isEqualTo(2);

        assertThat(APPLICATION_CONTEXTS).hasSize(1);

    }

}
