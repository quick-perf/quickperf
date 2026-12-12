/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.testngspringboottest.service;

import org.quickperf.spring.testngspringboottest.dto.PlayerWithTeamName;
import org.quickperf.spring.testngspringboottest.jpa.entity.Player;
import org.quickperf.spring.testngspringboottest.jpa.repository.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional(readOnly = true)
    public List<PlayerWithTeamName> findPlayersWithTeamName() {
        List<Player> players = playerRepository.findAll();
        return  players
               .stream()
               .map(player -> new PlayerWithTeamName(
                                     player.getFirstName()
                                   , player.getLastName()
                                   , player.getTeam().getName()
                               )
                     )
               .collect(Collectors.toList());
    }

}
