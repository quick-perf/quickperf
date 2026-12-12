/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.datasourcedelegation;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.quickperf.spring.springboottest.datasourcedelegation.ReadOnlyRoute.anH2DataSource;
import static org.quickperf.spring.springboottest.datasourcedelegation.ReadOnlyRoute.selectThrough;
import static org.quickperf.spring.springboottest.datasourcedelegation.ReadOnlyRoute.withReadOnlyTable;

/**
 * Verifies that a select is counted once on both routes when both DataSources are beans.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@Import(QueryCountingWithReadOnlyDataSourceBean.Config.class)
public class QueryCountingWithReadOnlyDataSourceBean {

    @Autowired
    private DataSource dataSource;

    @ExpectSelect(1)
    @Test
    void should_count_a_select_once_through_the_target_datasource() throws SQLException {
        selectThrough(dataSource, false);
    }

    @ExpectSelect(1)
    @Test
    void should_count_a_select_once_through_the_read_only_datasource() throws SQLException {
        selectThrough(dataSource, true);
    }

    // Wrong on purpose. The failure message states how many selects were really recorded,
    // which pins the count instead of only checking that nothing failed.
    @ExpectSelect(2)
    @Test
    void should_report_the_number_of_recorded_selects_through_the_read_only_datasource() throws SQLException {
        selectThrough(dataSource, true);
    }

    static class Config {

        @Bean
        DataSource targetDataSource() {
            return anH2DataSource();
        }

        @Bean
        DataSource readOnlyDataSource() {
            return withReadOnlyTable(anH2DataSource());
        }

        @Bean
        @Primary
        DataSource delegatingDataSource(@Qualifier("targetDataSource") DataSource targetDataSource,
                                        @Qualifier("readOnlyDataSource") DataSource readOnlyDataSource) {
            LazyConnectionDataSourceProxy delegatingDataSource = new LazyConnectionDataSourceProxy(targetDataSource);
            delegatingDataSource.setReadOnlyDataSource(readOnlyDataSource);
            return delegatingDataSource;
        }
    }
}
