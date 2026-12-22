/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.connectionleak;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.spring.springboottest.jpa.repository.PlayerRepository;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * With these properties, Hibernate obtains the connection of the test transaction when it executes the first SQL
 * statement, so in the test method: one data source is enough to keep a connection open at the end of the test method.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class}, properties = {
          "spring.datasource.hikari.auto-commit=false"
        , "spring.jpa.properties.hibernate.connection.provider_disables_autocommit=true"
})
@Transactional
@ExpectNoConnectionLeak
public class ConnectionObtainedLateByHibernate {

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void should_find_all_players() {
        playerRepository.findAll();
    }

}
