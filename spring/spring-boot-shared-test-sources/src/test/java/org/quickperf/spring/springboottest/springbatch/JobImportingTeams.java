/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
public class JobImportingTeams extends JobOfOneChunkStep {

    @AfterEach
    void deleteTheImportedTeams() {
        jdbcTemplate.update("delete from Team where id >= 1000");
    }

    // One batch of 5 teams
    @ExpectJdbcBatching
    @Test
    void should_import_5_teams_in_chunks_of_30() throws Exception {
        launchJobImportingTeams(5, 30);
    }

    // Batches of 30, 30 and 5 teams: the tables of Spring Batch do not count, although they are not batched
    @ExpectJdbcBatching(batchSize = 30)
    @Test
    void should_import_65_teams_in_chunks_of_30() throws Exception {
        launchJobImportingTeams(65, 30);
    }

    // 5 batches of 1 team, with the statements of Spring Batch between
    @ExpectJdbcBatching
    @Test
    void should_import_5_teams_in_chunks_of_1() throws Exception {
        launchJobImportingTeams(5, 1);
    }

}
