/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.connectionleak;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.SQLException;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@Import(TwoDataSources.class)
@Transactional
@ExpectNoConnectionLeak
public class ConnectionsNeverClosed {

    @Autowired
    @Qualifier("secondDataSource")
    private DataSource secondDataSource;

    @Test
    void should_not_close_a_connection_in_the_test_transaction() throws SQLException {
        secondDataSource.getConnection();
    }

    @Test
    void should_not_close_a_connection_after_the_test_transaction() throws SQLException {
        TestTransaction.end();
        secondDataSource.getConnection();
    }

}
