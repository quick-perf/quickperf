/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.testngspringboottest.controller;

import org.quickperf.spring.testngspringboottest.dto.PlayerWithTeamName;
import org.quickperf.spring.testngspringboottest.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PlayerController {

    @Autowired
    private PlayerService playerService;

    @GetMapping("/players")
    public List<PlayerWithTeamName> findAll() {
        return playerService.findPlayersWithTeamName();
    }

}
