/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.unusedconnection;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectAllConnectionsUsed;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

/**
 * By default, a connection of TransactionAwareDataSourceProxy takes a connection from the target data source only when
 * one of its methods needs it. Here, QuickPerf only sees the connection of Spring.
 */
@SpringBootGeneration.QuickPerfTest
@ExpectAllConnectionsUsed
public class TransactionAwareConnections {

    private final DataSource targetDataSource = new EmbeddedDatabaseBuilder()
            .setType(EmbeddedDatabaseType.H2)
            .generateUniqueName(true)
            .build();

    private final TransactionAwareDataSourceProxy transactionAwareDataSource
            = new TransactionAwareDataSourceProxy(targetDataSource);

    @Test
    void takes_no_connection_from_the_target() throws SQLException {
        openAndCloseAConnection();
    }

    @Test
    void takes_a_connection_from_the_target() throws SQLException {
        transactionAwareDataSource.setLazyTransactionalConnections(false);
        openAndCloseAConnection();
    }

    private void openAndCloseAConnection() throws SQLException {
        aDataSourceBuilder().buildProxy(transactionAwareDataSource).getConnection().close();
    }

}
