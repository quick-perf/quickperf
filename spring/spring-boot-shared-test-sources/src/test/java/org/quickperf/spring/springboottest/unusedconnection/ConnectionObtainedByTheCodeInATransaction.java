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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * The connection of the transaction is used. The other one, which the code obtains itself, is not.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@ExpectAllConnectionsUsed
public class ConnectionObtainedByTheCodeInATransaction {

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private DataSource dataSource;

    @Test
    void should_find_all_players() {
        new TransactionTemplate(transactionManager).execute(status -> {
            playerRepository.findAll();
            openAndCloseAConnection();
            return null;
        });
    }

    private void openAndCloseAConnection() {
        try {
            dataSource.getConnection().close();
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

}
