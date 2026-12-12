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
import org.quickperf.sql.annotation.ProfileConnection;
import org.quickperf.sql.connection.Level;
import org.quickperf.writer.WriterFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ContextConfiguration;

import javax.sql.DataSource;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.sql.SQLException;

import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.anH2DataSource;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.executeOneSelect;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.profilingFilePath;

/**
 * Verifies that the select and connection events of a datasource-proxy ProxyDataSource bean of the
 * application are recorded once when it delegates to another DataSource bean. Both beans are proxied.
 */
@RunWith(QuickPerfSpringRunner.class)
@ContextConfiguration(classes = ApplicationProxyDataSourceBeanDelegatingToADataSourceBean.Config.class)
public class ApplicationProxyDataSourceBeanDelegatingToADataSourceBean {

    public static final String PROFILING_FILE_PATH = profilingFilePath("application-proxy-datasource-bean-delegating-to-a-datasource-bean-profiling.txt");

    @Autowired
    private DataSource dataSource;

    @ExpectSelect(1)
    @ProfileConnection(level = Level.TRACE, writerFactory = ProfilingFileWriter.class)
    @Test
    public void execute_one_select() throws SQLException {
        executeOneSelect(dataSource);
    }

    public static class ProfilingFileWriter implements WriterFactory {
        @Override
        public Writer buildWriter() throws IOException {
            return new FileWriter(PROFILING_FILE_PATH);
        }
    }

    @Configuration
    static class Config {

        @Bean
        public DataSource targetDataSource() {
            return anH2DataSource("application-proxy-datasource-bean-delegating-to-a-datasource-bean");
        }

        @Bean
        @Primary
        public DataSource applicationProxyDataSource() {
            return new ProxyDataSource(targetDataSource());
        }

        @Bean
        public static QuickPerfProxyBeanPostProcessor dataSourceBeanPostProcessor() {
            return new QuickPerfProxyBeanPostProcessor();
        }
    }
}
