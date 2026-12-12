/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.service;

import org.quickperf.spring.springboottest.dto.PlayerWithTeamName;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class AsyncPlayerService {

    private final PlayerService playerService;

    public AsyncPlayerService(PlayerService playerService) {
        this.playerService = playerService;
    }

    @Async
    public CompletableFuture<List<PlayerWithTeamName>> findPlayersWithTeamNameAsync() {
        List<PlayerWithTeamName> result = playerService.findPlayersWithTeamName();
        return CompletableFuture.completedFuture(result);
    }

}
