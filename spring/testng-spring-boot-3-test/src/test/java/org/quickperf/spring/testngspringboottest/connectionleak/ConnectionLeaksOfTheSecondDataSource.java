/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.testngspringboottest.connectionleak;

import org.quickperf.spring.testngspringboottest.FootballApplication;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.quickperf.testng.QuickPerfSqlTestNGListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.transaction.annotation.Transactional;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import javax.sql.DataSource;
import java.sql.SQLException;

/**
 * The transaction manager uses the first data source.
 */
@SpringBootTest(classes = {FootballApplication.class})
@Import(ConnectionLeaksOfTheSecondDataSource.TwoDataSources.class)
@Listeners(QuickPerfSqlTestNGListener.class)
@Transactional
public class ConnectionLeaksOfTheSecondDataSource extends AbstractTestNGSpringContextTests {

    @Autowired
    @Qualifier("secondDataSource")
    private DataSource secondDataSource;

    @ExpectNoConnectionLeak
    @Test(priority = 1)
    public void should_let_spring_close_the_connection_at_the_end_of_the_test_transaction() {
        executeOneSelect();
    }

    @ExpectNoConnectionLeak
    @Test(priority = 2)
    public void should_not_close_the_connection() throws SQLException {
        secondDataSource.getConnection();
    }

    @ExpectNoConnectionLeak
    @Test(priority = 3)
    public void should_let_spring_close_the_connection_after_a_test_with_a_leak() {
        executeOneSelect();
    }

    private void executeOneSelect() {
        new JdbcTemplate(secondDataSource)
                .queryForObject("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES", Integer.class);
    }

    static class TwoDataSources {

        @Bean
        @Primary
        DataSource firstDataSource() {
            return buildDataSource();
        }

        @Bean
        DataSource secondDataSource() {
            return buildDataSource();
        }

        private static DataSource buildDataSource() {
            return new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.H2)
                    .generateUniqueName(true)
                    .build();
        }

    }

}
