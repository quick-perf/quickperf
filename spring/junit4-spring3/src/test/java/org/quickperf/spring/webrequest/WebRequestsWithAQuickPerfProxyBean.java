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
import org.springframework.test.context.ContextConfiguration;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.quickperf.spring.webrequest.WebRequestTestSupport.aDataSourceWithATeamTable;
import static org.quickperf.spring.webrequest.WebRequestTestSupport.addTeamsInAWebRequest;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

@RunWith(QuickPerfSpringRunner.class)
@ContextConfiguration(classes = WebRequestsWithAQuickPerfProxyBean.Config.class)
public class WebRequestsWithAQuickPerfProxyBean {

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
            return aDataSourceBuilder().buildProxy(aDataSourceWithATeamTable("web-requests-quickperf-proxy"));
        }

        @Bean
        public static QuickPerfProxyBeanPostProcessor dataSourceBeanPostProcessor() {
            return new QuickPerfProxyBeanPostProcessor();
        }

    }

}
