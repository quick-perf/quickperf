/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.datajpatest;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.quickperf.spring.junit4.QuickPerfSpringRunner;
import org.quickperf.spring.springboottest.jpa.entity.Player;
import org.quickperf.spring.springboottest.jpa.repository.PlayerRepository;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(QuickPerfSpringRunner.class)
@DataJpaTest
public class DetectionOfNPlusOneSelectWithDataJpa {

    @Autowired
    private PlayerRepository playerRepository;

    @ExpectSelect(1)
    @Test
    public void should_find_all_players_with_team_name() {

        List<Player> players = playerRepository.findAll();

        List<String> teamNames = players.stream()
                .map(player -> player.getTeam().getName())
                .collect(Collectors.toList());

        assertThat(teamNames).hasSize(2);

    }

}
