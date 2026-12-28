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

import java.util.Collections;

/**
 * The transaction of the repository method takes a connection, and Spring Data JPA executes no SQL for an empty list.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@ExpectAllConnectionsUsed
public class TransactionWithoutSql {

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void should_find_no_player() {
        playerRepository.findAllById(Collections.emptyList());
    }

}
