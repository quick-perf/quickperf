/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;

abstract class JobOfTwoSteps extends SpringBatchJob {

    static final Tasklet WITHOUT_SQL = (contribution, chunkContext) -> null;

    void launchJob(Tasklet firstStep, Tasklet secondStep) throws Exception {
        launch(new JobBuilder("job", jobRepository)
                .start(new StepBuilder("step 1", jobRepository).tasklet(firstStep, transactionManager).build())
                .next(new StepBuilder("step 2", jobRepository).tasklet(secondStep, transactionManager).build()));
    }

}
