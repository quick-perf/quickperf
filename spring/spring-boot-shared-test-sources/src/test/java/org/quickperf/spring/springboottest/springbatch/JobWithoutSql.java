/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectNoNPlusOneSelects;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
public class JobWithoutSql extends JobOfTwoSteps {

    @ExpectNoNPlusOneSelects
    @Test
    void should_launch_a_job_whose_steps_execute_no_sql() throws Exception {
        launchJob(WITHOUT_SQL, WITHOUT_SQL);
    }

}
