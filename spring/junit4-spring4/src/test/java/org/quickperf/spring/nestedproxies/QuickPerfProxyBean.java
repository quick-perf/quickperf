/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.nestedproxies;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.quickperf.spring.junit4.QuickPerfSpringRunner;
import org.quickperf.spring.sql.QuickPerfProxiedDataSource;
import org.quickperf.spring.sql.QuickPerfProxyBeanPostProcessor;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.sql.annotation.ProfileConnection;
import org.quickperf.sql.connection.Level;
import org.quickperf.writer.WriterFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;

import javax.sql.DataSource;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.anH2DataSource;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.executeOneSelect;
import static org.quickperf.spring.nestedproxies.NestedProxiesTestSupport.profilingFilePath;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

/**
 * Verifies that a DataSource bean built with QuickPerfSqlDataSourceBuilder is not proxied again,
 * and that its select and connection events are recorded once.
 */
@RunWith(QuickPerfSpringRunner.class)
@ContextConfiguration(classes = QuickPerfProxyBean.Config.class)
public class QuickPerfProxyBean {

    public static final String PROFILING_FILE_PATH = profilingFilePath("quickperf-proxy-bean-profiling.txt");

    @Autowired
    private DataSource dataSource;

    @ExpectSelect(1)
    @ProfileConnection(level = Level.TRACE, writerFactory = ProfilingFileWriter.class)
    @Test
    public void execute_one_select() throws SQLException {
        assertThat(dataSource).isNotInstanceOf(QuickPerfProxiedDataSource.class);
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
            return aDataSourceBuilder().buildProxy(anH2DataSource("quickperf-proxy-bean"));
        }

        @Bean
        public static QuickPerfProxyBeanPostProcessor dataSourceBeanPostProcessor() {
            return new QuickPerfProxyBeanPostProcessor();
        }
    }
}
