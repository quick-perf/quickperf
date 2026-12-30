/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.jdbcbatching;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectInsert;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class, TeamController.class})
@SpringBootGeneration.AutoConfigureMockMvc
public class JdbcBatchingOfWebRequests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void deleteTheAddedTeams() {
        jdbcTemplate.update("delete from Team where id >= 100");
    }

    @ExpectInsert(2)
    @ExpectJdbcBatching
    @Test
    void should_add_two_teams() throws Exception {
        mockMvc.perform(post("/teams").param("ids", "100")).andExpect(status().isOk());
        mockMvc.perform(post("/teams").param("ids", "101")).andExpect(status().isOk());
    }

    @ExpectInsert(5)
    @ExpectJdbcBatching
    @Test
    void should_add_five_teams() throws Exception {
        for (int id = 100; id < 105; id++) {
            mockMvc.perform(post("/teams").param("ids", String.valueOf(id))).andExpect(status().isOk());
        }
    }

}
