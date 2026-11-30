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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

class SpringBootSqlTest {

    @ParameterizedTest
    @ValueSource(classes = {
            FullContext.class, JdbcSlice.class, DataJdbcSlice.class, DataJpaSlice.class, JooqSlice.class
    })
    void should_count_the_selects_of_each_test_context(Class<?> scenario) {
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(
                LauncherDiscoveryRequestBuilder.request().selectors(selectClass(scenario)).build(), listener);

        TestExecutionSummary result = listener.getSummary();
        assertThat(result.getFailures()).hasSize(1);
        assertThat(result.getFailures().get(0).getException())
                .hasMessageContaining("You may think that <1> select statement was sent to the database")
                .hasMessageContaining("there are in fact <2>");
        assertThat(result.getTestsSucceededCount()).isEqualTo(1);
    }

    // Spring Boot builds these contexts from FootballApplication, the @SpringBootConfiguration found in this package.
    // A second @SpringBootConfiguration class in this package or its subpackages would make it fail.
    abstract static class SelectScenarios {

        @Autowired
        private DataSource dataSource;

        @Test
        @ExpectSelect(1)
        void should_pass_when_the_count_matches() {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            assertThat(jdbc.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
        }

        @Test
        @ExpectSelect(1)
        void should_fail_when_the_count_differs() {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            assertThat(jdbc.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
            assertThat(jdbc.queryForObject("SELECT 2", Integer.class)).isEqualTo(2);
        }
    }

    @SpringBootGeneration.QuickPerfTest
    @SpringBootTest
    static class FullContext extends SelectScenarios {
    }

    @SpringBootGeneration.QuickPerfTest
    @SpringBootGeneration.JdbcTest
    static class JdbcSlice extends SelectScenarios {
    }

    @SpringBootGeneration.QuickPerfTest
    @SpringBootGeneration.DataJdbcTest
    static class DataJdbcSlice extends SelectScenarios {
    }

    @SpringBootGeneration.QuickPerfTest
    @SpringBootGeneration.DataJpaTest
    static class DataJpaSlice extends SelectScenarios {
    }

    @SpringBootGeneration.QuickPerfTest
    @SpringBootGeneration.JooqTest
    static class JooqSlice extends SelectScenarios {
    }
}
