/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.jdbcbatching;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class, TeamController.class, TeamFilter.class})
@SpringBootGeneration.AutoConfigureMockMvc
public class JdbcBatchingOfALoop {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void deleteTheAddedTeams() {
        jdbcTemplate.update("delete from Team where id >= 100");
    }

    @ExpectJdbcBatching
    @Test
    void should_add_two_teams_with_a_loop_in_one_request() throws Exception {
        mockMvc.perform(post("/teams").param("ids", "100", "101")).andExpect(status().isOk());
    }

    @ExpectJdbcBatching
    @Test
    void should_add_two_teams_with_a_filter_and_a_controller_in_one_request() throws Exception {
        mockMvc.perform(post("/teams").param(TeamFilter.ID_PARAMETER, "100").param("ids", "101")).andExpect(status().isOk());
    }

    @ExpectJdbcBatching
    @Test
    void should_add_three_teams_with_a_loop_in_the_test() {
        for (int id = 100; id < 103; id++) {
            jdbcTemplate.update("insert into Team (id, name) values (?, ?)", id, "Team " + id);
        }
    }

}
