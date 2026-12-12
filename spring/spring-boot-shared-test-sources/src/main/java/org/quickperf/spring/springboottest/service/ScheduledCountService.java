/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.service;

import org.quickperf.spring.springboottest.jpa.repository.PlayerRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
public class ScheduledCountService {

    private final PlayerRepository playerRepository;

    private volatile boolean armed = false;

    private volatile CountDownLatch done;

    public ScheduledCountService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public void arm() {
        done = new CountDownLatch(1);
        armed = true;
    }

    @Scheduled(fixedRate = 100)
    public void scheduledCount() {
        if (armed) {
            armed = false;
            playerRepository.count();
            done.countDown();
        }
    }

    public boolean awaitExecution(long timeoutMs) throws InterruptedException {
        return done != null && done.await(timeoutMs, TimeUnit.MILLISECONDS);
    }

}
