/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.springbatch;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.builder.SimpleJobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * This class and its subclasses import only classes that have the same package in Spring Batch 5 (Spring Boot 3) and 6
 * (Spring Boot 4). This is not the case of Job, Step, JobExecution, ItemReader and ItemWriter.
 */
// Spring Batch 6 deprecates JobLauncher and JobLauncherTestUtils, and Spring Batch 5 does not have their replacements
@SuppressWarnings("removal")
abstract class SpringBatchJob {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    JobRepository jobRepository;

    @Autowired
    PlatformTransactionManager transactionManager;

    void launch(SimpleJobBuilder job) throws Exception {

        JobLauncherTestUtils jobLauncherTestUtils = new JobLauncherTestUtils();
        jobLauncherTestUtils.setJobLauncher(jobLauncher);
        jobLauncherTestUtils.setJobRepository(jobRepository);
        jobLauncherTestUtils.setJob(job.build());

        var jobExecution = jobLauncherTestUtils.launchJob();

        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

    }

}
