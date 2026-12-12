/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.nestedproxies;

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
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.test.context.ContextConfiguration;

import javax.sql.DataSource;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.sql.SQLException;

import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.anH2DataSource;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.executeOneSelect;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.profilingFilePath;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

/**
 * Verifies that the select and connection events of a DataSource bean delegating to a proxy built
 * with QuickPerfSqlDataSourceBuilder are recorded once. The connection proxy of
 * LazyConnectionDataSourceProxy hides the connection of the QuickPerf proxy, so a QuickPerf proxy
 * of this bean would report the connection events again.
 */
@RunWith(QuickPerfSpringRunner.class)
@ContextConfiguration(classes = LazyDataSourceAroundAQuickPerfProxy.Config.class)
public class LazyDataSourceAroundAQuickPerfProxy {

    public static final String PROFILING_FILE_PATH = profilingFilePath("lazy-datasource-around-a-quickperf-proxy-profiling.txt");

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
        public DataSource dataSource() {
            DataSource quickPerfProxy = aDataSourceBuilder().buildProxy(anH2DataSource("lazy-datasource-around-a-quickperf-proxy"));
            return new LazyConnectionDataSourceProxy(quickPerfProxy);
        }

        @Bean
        public static QuickPerfProxyBeanPostProcessor dataSourceBeanPostProcessor() {
            return new QuickPerfProxyBeanPostProcessor();
        }
    }
}
