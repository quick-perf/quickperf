/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.unusedconnection;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.spring.springboottest.jpa.repository.PlayerRepository;
import org.quickperf.sql.annotation.ExpectAllConnectionsUsed;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@ExpectAllConnectionsUsed
public class TransactionWithSql {

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void should_find_all_players() {
        playerRepository.findAll();
    }

}
