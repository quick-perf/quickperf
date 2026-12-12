/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.service;

import org.quickperf.spring.springboottest.dto.PlayerWithTeamName;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class CompletableFuturePlayerService {

    private final PlayerService playerService;

    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public CompletableFuturePlayerService(PlayerService playerService) {
        this.playerService = playerService;
    }

    public List<PlayerWithTeamName> findPlayersWithTeamNameInBackground() throws Exception {
        return CompletableFuture.supplyAsync(
                () -> playerService.findPlayersWithTeamName(),
                executor
        ).get();
    }

}
