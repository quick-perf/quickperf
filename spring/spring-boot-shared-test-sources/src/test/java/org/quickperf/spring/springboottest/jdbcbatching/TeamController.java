/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.jdbcbatching;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * A <code>TestConfiguration</code>, so that the other tests do not find this controller.
 */
@TestConfiguration
@RestController
public class TeamController {

    private final JdbcTemplate jdbcTemplate;

    TeamController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /** One INSERT for each id, each one in its own transaction. */
    @PostMapping("/teams")
    void addTeams(@RequestParam("ids") List<Long> ids) {
        for (Long id : ids) {
            jdbcTemplate.update("insert into Team (id, name) values (?, ?)", id, "Team " + id);
        }
    }

}
