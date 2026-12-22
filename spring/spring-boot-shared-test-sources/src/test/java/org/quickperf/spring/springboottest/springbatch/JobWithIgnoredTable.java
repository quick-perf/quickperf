/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectNoNPlusOneSelects;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
public class JobWithIgnoredTable extends JobOfTwoSteps {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // The tables of the Spring Batch metadata are still ignored
    @ExpectNoNPlusOneSelects(ignoredTables = "PLAYER")
    @Test
    void should_launch_a_job_with_a_step_executing_one_select_per_player() throws Exception {

        Tasklet oneSelectPerPlayer = (contribution, chunkContext) -> {
            for (Long playerId : jdbcTemplate.queryForList("SELECT id FROM Player", Long.class)) {
                jdbcTemplate.queryForObject("SELECT lastName FROM Player WHERE id = ?", String.class, playerId);
            }
            return null;
        };

        launchJob(oneSelectPerPlayer, WITHOUT_SQL);

    }

}
