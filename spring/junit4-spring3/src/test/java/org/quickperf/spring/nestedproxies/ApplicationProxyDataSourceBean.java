/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.nestedproxies;

import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.quickperf.spring.junit4.QuickPerfSpringRunner;
import org.quickperf.spring.sql.QuickPerfProxyBeanPostProcessor;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.anH2DataSource;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.executeOneSelect;

/**
 * Verifies that the select of a datasource-proxy ProxyDataSource bean of the application is recorded.
 */
@RunWith(QuickPerfSpringRunner.class)
@ContextConfiguration(classes = ApplicationProxyDataSourceBean.Config.class)
public class ApplicationProxyDataSourceBean {

    @Autowired
    private DataSource dataSource;

    @ExpectSelect(1)
    @Test
    public void execute_one_select() throws SQLException {
        executeOneSelect(dataSource);
    }

    @Configuration
    static class Config {

        @Bean
        public DataSource dataSource() {
            return new ProxyDataSource(anH2DataSource("application-proxy-datasource-bean"));
        }

        @Bean
        public static QuickPerfProxyBeanPostProcessor dataSourceBeanPostProcessor() {
            return new QuickPerfProxyBeanPostProcessor();
        }
    }
}
