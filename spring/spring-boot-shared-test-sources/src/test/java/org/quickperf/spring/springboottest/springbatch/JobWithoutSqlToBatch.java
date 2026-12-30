/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
public class JobWithoutSqlToBatch extends JobOfTwoSteps {

    @ExpectJdbcBatching
    @Test
    void should_launch_a_job_whose_steps_execute_no_sql() throws Exception {
        launchJob(WITHOUT_SQL, WITHOUT_SQL);
    }

    // The INSERTs and the UPDATEs of the Spring Batch tables would fail this test: they are not batched
    @ExpectJdbcBatching(batchSize = 30)
    @Test
    void should_launch_a_job_whose_steps_execute_no_sql_expecting_a_batch_size() throws Exception {
        launchJob(WITHOUT_SQL, WITHOUT_SQL);
    }

}
