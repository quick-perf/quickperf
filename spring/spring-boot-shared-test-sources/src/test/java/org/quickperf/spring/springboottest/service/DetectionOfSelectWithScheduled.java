/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.service;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class, DetectionOfSelectWithScheduled.SchedulingConfig.class})
public class DetectionOfSelectWithScheduled {

    @TestConfiguration
    @EnableScheduling
    static class SchedulingConfig {
    }

    @Autowired
    private ScheduledCountService scheduledCountService;

    @ExpectSelect(0)
    @Test
    void should_detect_select_from_scheduled_task() throws InterruptedException {

        // GIVEN
        scheduledCountService.arm();

        // WHEN
        boolean executed = scheduledCountService.awaitExecution(5000);

        // THEN
        assertThat(executed).isTrue();

    }

}
