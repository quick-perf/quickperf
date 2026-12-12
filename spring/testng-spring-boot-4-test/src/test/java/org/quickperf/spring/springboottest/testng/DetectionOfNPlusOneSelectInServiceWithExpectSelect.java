/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.testng;

import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.dto.PlayerWithTeamName;
import org.quickperf.spring.springboottest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.testng.QuickPerfSqlTestNGListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {FootballApplication.class})
@Listeners(QuickPerfSqlTestNGListener.class)
public class DetectionOfNPlusOneSelectInServiceWithExpectSelect extends AbstractTestNGSpringContextTests {

    @Autowired
    private PlayerService playerService;

    @ExpectSelect(1)
    @Test
    public void should_find_all_players_with_team_name() {

        List<PlayerWithTeamName> playersWithTeamName = playerService.findPlayersWithTeamName();

        assertThat(playersWithTeamName).hasSize(2);

    }

}
