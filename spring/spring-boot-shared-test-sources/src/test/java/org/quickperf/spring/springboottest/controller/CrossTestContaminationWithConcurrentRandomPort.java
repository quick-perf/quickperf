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
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class}
              , webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
public class CrossTestContaminationWithConcurrentRandomPort {

    // Counted down by the no-SQL test from its test method body, where its
    // recorder is registered, so that the SQL-firing test does not run its
    // work until both recorders are simultaneously registered (the
    // contamination trigger condition). Counting down in @BeforeEach would
    // be too early: QuickPerf registers the recorders after @BeforeEach.
    private static volatile CountDownLatch NO_SQL_TEST_RECORDING;

    // Released by the SQL-firing test's @AfterEach AFTER its Tomcat-worker
    // SQL has flushed and its recorder has been unregistered. The no-SQL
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

    @LocalServerPort
    private int port;

    // A Spring Framework client: Spring Boot 4 moved TestRestTemplate to another package, and Spring Boot 4.2
    // deprecates it for removal
    private final RestClient restClient = RestClient.create();

    @ExpectSelect(3)
    @Test
    void test_with_select() throws InterruptedException {
        // Wait until both tests are registered, so the Tomcat worker
        // takes the active-set fallback with two distinct owners live.
        assertThat(NO_SQL_TEST_RECORDING.await(30, TimeUnit.SECONDS))
                .as("both tests registered")
                .isTrue();
        // 1 SELECT for players + 2 SELECTs for lazy-loaded teams (N+1)
        String url = "http://localhost:" + port + "/players";
        ParameterizedTypeReference<List<PlayerWithTeamName>> paramType
                = new ParameterizedTypeReference<>() {};
        ResponseEntity<List<PlayerWithTeamName>> response = restClient
                .get().uri(url)
                .retrieve()
                .toEntity(paramType);
    }

    @AfterEach
    void releaseWorkerDone() {
        WORKER_DONE.countDown();
    }

    @ExpectSelect(0)
    @Test
    void test_with_no_sql() throws InterruptedException {
        NO_SQL_TEST_RECORDING.countDown();
        // Keep this test's recorder active until the Tomcat worker of the
        // sibling test has flushed and unregistered, then run the
        // @ExpectSelect(0) assertion. The latch replaces a brittle
        // wall-clock Thread.sleep, removing slow-CI / debug-attach flakes.
        WORKER_DONE.await(30, TimeUnit.SECONDS);
    }

}
