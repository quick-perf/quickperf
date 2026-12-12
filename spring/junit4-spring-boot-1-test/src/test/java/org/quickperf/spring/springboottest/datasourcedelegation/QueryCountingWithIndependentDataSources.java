/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.datasourcedelegation;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.quickperf.spring.junit4.QuickPerfSpringRunner;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;


/**
 * Verifies that each DataSource bean is still counted when the beans do not delegate to
 * each other.
 */
@RunWith(QuickPerfSpringRunner.class)
@SpringBootTest(classes = {FootballApplication.class})
@Import(QueryCountingWithIndependentDataSources.Config.class)
public class QueryCountingWithIndependentDataSources {

    @Autowired
    @Qualifier("firstDataSource")
    private DataSource firstDataSource;

    @Autowired
    @Qualifier("secondDataSource")
    private DataSource secondDataSource;

    @ExpectSelect(2)
    @Test
    public void should_count_the_selects_of_each_datasource_bean_when_they_do_not_delegate() {
        executeOneSelectOnEachDataSource();
    }

    // Wrong on purpose. The failure message states how many selects were really recorded,
    // which pins the count instead of only checking that nothing failed.
    @ExpectSelect(3)
    @Test
    public void should_report_the_number_of_recorded_selects() {
        executeOneSelectOnEachDataSource();
    }

    private void executeOneSelectOnEachDataSource() {
        String select = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES";

        new JdbcTemplate(firstDataSource).queryForObject(select, Integer.class);
        new JdbcTemplate(secondDataSource).queryForObject(select, Integer.class);
    }

    static class Config {

        @Bean
        @Primary
        DataSource firstDataSource() {
            return new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.HSQL)
                    .generateUniqueName(true)
                    .build();
        }

        @Bean
        DataSource secondDataSource() {
            return new EmbeddedDatabaseBuilder()
                    .setType(EmbeddedDatabaseType.HSQL)
                    .generateUniqueName(true)
                    .build();
        }
    }
}
