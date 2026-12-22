/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Imports only classes that have the same package in Spring Batch 5 (Spring Boot 3) and 6 (Spring Boot 4). This is not
 * the case of Job, Step and JobExecution.
 */
// Spring Batch 6 deprecates JobLauncher and JobLauncherTestUtils, and Spring Batch 5 does not have their replacements
@SuppressWarnings("removal")
abstract class JobOfTwoSteps {

    static final Tasklet WITHOUT_SQL = (contribution, chunkContext) -> null;

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    void launchJob(Tasklet firstStep, Tasklet secondStep) throws Exception {

        var job = new JobBuilder("job", jobRepository)
                .start(new StepBuilder("step 1", jobRepository).tasklet(firstStep, transactionManager).build())
                .next(new StepBuilder("step 2", jobRepository).tasklet(secondStep, transactionManager).build())
                .build();

        JobLauncherTestUtils jobLauncherTestUtils = new JobLauncherTestUtils();
        jobLauncherTestUtils.setJobLauncher(jobLauncher);
        jobLauncherTestUtils.setJobRepository(jobRepository);
        jobLauncherTestUtils.setJob(job);

        var jobExecution = jobLauncherTestUtils.launchJob();

        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

    }

}
