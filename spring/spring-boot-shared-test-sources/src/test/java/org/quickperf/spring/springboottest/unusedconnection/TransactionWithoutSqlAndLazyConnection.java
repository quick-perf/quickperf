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
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;
import java.util.Collections;

/**
 * The transaction gets a lazy connection, which takes no connection from the target data source. The target is not a
 * bean, so QuickPerf only sees the lazy connection.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@Import(TransactionWithoutSqlAndLazyConnection.Config.class)
@ExpectAllConnectionsUsed
public class TransactionWithoutSqlAndLazyConnection {

    @Autowired
    private PlayerRepository playerRepository;

    @Test
    void should_find_no_player() {
        playerRepository.findAllById(Collections.emptyList());
    }

    static class Config {

        @Bean
        DataSource dataSource() {
            DataSource targetDataSource = new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.H2)
                    .generateUniqueName(true)
                    .build();
            return new LazyConnectionDataSourceProxy(targetDataSource);
        }

    }

}
