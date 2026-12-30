/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.jdbcbatching;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Sends the INSERT of {@link TeamController} too. A filter and a controller get two different
 * <code>RequestAttributes</code> objects for the same request.
 */
@TestConfiguration
public class TeamFilter extends OncePerRequestFilter {

    static final String ID_PARAMETER = "idOfTheFilter";

    private final JdbcTemplate jdbcTemplate;

    TeamFilter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String id = request.getParameter(ID_PARAMETER);
        if (id != null) {
            jdbcTemplate.update("insert into Team (id, name) values (?, ?)", Long.valueOf(id), "Team " + id);
        }
        filterChain.doFilter(request, response);
    }

}
