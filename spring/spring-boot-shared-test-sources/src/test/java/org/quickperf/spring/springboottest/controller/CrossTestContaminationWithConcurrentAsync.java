/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.spring.springboottest.dto.PlayerWithTeamName;
import org.quickperf.spring.springboottest.service.AsyncPlayerService;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
public class CrossTestContaminationWithConcurrentAsync {

    // Counted down by the no-SQL test from its test method body, where its
    // recorder is registered, so that the SQL-firing test does not run its
    // work until both recorders are simultaneously registered (the
    // contamination trigger condition). Counting down in @BeforeEach would
    // be too early: QuickPerf registers the recorders after @BeforeEach.
    private static volatile CountDownLatch NO_SQL_TEST_RECORDING;

    // Released by the SQL-firing test's @AfterEach AFTER its @Async worker
    // has completed and its recorder has been unregistered. The no-SQL
    // test awaits this so its assertion observes the post-flush state.
    private static volatile CountDownLatch WORKER_DONE;

    // Per run, so that the tests wait for each other again when they are
    // executed again in the same JVM (IDE repeat, Surefire
    // rerunFailingTestsCount)
    @BeforeAll
    static void createLatches() {
        NO_SQL_TEST_RECORDING = new CountDownLatch(1);
        WORKER_DONE = new CountDownLatch(1);
    }

    @Autowired
    private AsyncPlayerService asyncPlayerService;

    @ExpectSelect(3)
    @Test
    void test_with_async_select() throws Exception {
        // Wait until both tests are registered, so the @Async worker
        // takes the active-set fallback with two distinct owners live.
        assertThat(NO_SQL_TEST_RECORDING.await(30, TimeUnit.SECONDS))
                .as("both tests registered")
                .isTrue();
        // SQL executes on a Spring @Async executor thread (not the test thread).
        // 1 SELECT for players + 2 SELECTs for lazy-loaded teams (N+1)
        CompletableFuture<List<PlayerWithTeamName>> future =
                asyncPlayerService.findPlayersWithTeamNameAsync();
        List<PlayerWithTeamName> players = future.get();
        assertThat(players).hasSize(2);
    }

    @AfterEach
    void releaseWorkerDone() {
        WORKER_DONE.countDown();
    }

    @ExpectSelect(0)
    @Test
    void test_with_no_sql() throws InterruptedException {
        NO_SQL_TEST_RECORDING.countDown();
        // Keep this test's recorder active until the @Async worker of the
        // sibling test has flushed and unregistered, then run the
        // @ExpectSelect(0) assertion. The latch replaces a brittle
        // wall-clock Thread.sleep, removing slow-CI / debug-attach flakes.
        WORKER_DONE.await(30, TimeUnit.SECONDS);
    }

}
