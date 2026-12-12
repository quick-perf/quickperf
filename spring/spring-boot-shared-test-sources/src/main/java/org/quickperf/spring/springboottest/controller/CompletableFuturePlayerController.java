/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.controller;

import org.quickperf.spring.springboottest.dto.PlayerWithTeamName;
import org.quickperf.spring.springboottest.service.CompletableFuturePlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CompletableFuturePlayerController {

    @Autowired
    private CompletableFuturePlayerService completableFuturePlayerService;

    @GetMapping("/cf/players")
    public List<PlayerWithTeamName> findAllCf() throws Exception {
        return completableFuturePlayerService.findPlayersWithTeamNameInBackground();
    }

}
