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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

/**
 * Each test method obtains a connection that Spring closes at the end of the test transaction.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@Import(TwoDataSources.class)
@Transactional
@ExpectNoConnectionLeak
public class ConnectionsOpenUntilTheEndOfTheTestTransaction {

    @Autowired
    @Qualifier("secondDataSource")
    private DataSource secondDataSource;

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void should_use_a_data_source_that_the_transaction_manager_does_not_use() {
        new JdbcTemplate(secondDataSource)
                .queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES", Integer.class);
    }

    @Test
    void should_use_a_test_transaction_started_by_the_test_method() {
        TestTransaction.end();
        TestTransaction.start();
        playerRepository.findAll();
    }

}
