/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.webrequest;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.quickperf.spring.junit4.QuickPerfSpringRunner;
import org.quickperf.spring.sql.QuickPerfProxyBeanPostProcessor;
import org.quickperf.sql.annotation.ExpectInsert;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.test.context.ContextConfiguration;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.quickperf.spring.webrequest.WebRequestTestSupport.aDataSourceWithATeamTable;
import static org.quickperf.spring.webrequest.WebRequestTestSupport.addTeamsInAWebRequest;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

/** The DataSource bean delegates to a proxy built with QuickPerfSqlDataSourceBuilder, which records the SQL. */
@RunWith(QuickPerfSpringRunner.class)
@ContextConfiguration(classes = WebRequestsWithALazyDataSourceAroundAQuickPerfProxy.Config.class)
public class WebRequestsWithALazyDataSourceAroundAQuickPerfProxy {

    @Autowired
    private DataSource dataSource;

    @ExpectInsert(2)
    @ExpectJdbcBatching
    @Test
    public void two_web_requests() throws SQLException {
        addTeamsInAWebRequest(dataSource, "Manchester United");
        addTeamsInAWebRequest(dataSource, "Atletico de Madrid");
    }

    @ExpectInsert(2)
    @ExpectJdbcBatching
    @Test
    public void a_loop_in_one_web_request() throws SQLException {
        addTeamsInAWebRequest(dataSource, "Manchester United", "Atletico de Madrid");
    }

    @Configuration
    static class Config {

        @Bean
        public DataSource dataSource() throws SQLException {
            return new LazyConnectionDataSourceProxy(aDataSourceBuilder().buildProxy(aDataSourceWithATeamTable("web-requests-lazy")));
        }

        @Bean
        public static QuickPerfProxyBeanPostProcessor dataSourceBeanPostProcessor() {
            return new QuickPerfProxyBeanPostProcessor();
        }

    }

}
