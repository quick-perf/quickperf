/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;

// Spring Batch 6 deprecates chunk(int, PlatformTransactionManager), and Spring Batch 5 does not have its replacement
@SuppressWarnings("removal")
abstract class JobOfOneChunkStep extends SpringBatchJob {

    @Autowired
    JdbcTemplate jdbcTemplate;

    void launchJobImportingTeams(int numberOfTeams, int chunkSize) throws Exception {

        var ids = LongStream.range(1000, 1000 + numberOfTeams).iterator();

        var importTeams = new StepBuilder("import teams", jobRepository)
                .<Long, Long>chunk(chunkSize, transactionManager)
                .reader(() -> ids.hasNext() ? ids.next() : null)
                .writer(chunk -> insertTeams(chunk.getItems()))
                .build();

        launch(new JobBuilder("job", jobRepository).start(importTeams));

    }

    // One JDBC batch for each chunk
    private void insertTeams(List<? extends Long> ids) {
        List<Object[]> teams = new ArrayList<>();
        for (Long id : ids) {
            teams.add(new Object[] {id, "Team " + id});
        }
        jdbcTemplate.batchUpdate("insert into Team (id, name) values (?, ?)", teams);
    }

}
