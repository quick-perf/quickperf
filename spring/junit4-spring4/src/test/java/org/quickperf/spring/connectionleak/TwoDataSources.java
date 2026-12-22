/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.connectionleak;

import org.quickperf.spring.sql.QuickPerfProxyBeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * The transaction manager uses the first data source.
 */
@Configuration
public class TwoDataSources {

    @Bean
    public static QuickPerfProxyBeanPostProcessor quickPerfProxyBeanPostProcessor() {
        return new QuickPerfProxyBeanPostProcessor();
    }

    @Bean
    @Primary
    public DataSource firstDataSource() {
        return buildDataSource();
    }

    @Bean
    public DataSource secondDataSource() {
        return buildDataSource();
    }

    @Bean
    public PlatformTransactionManager transactionManager() {
        return new DataSourceTransactionManager(firstDataSource());
    }

    private static DataSource buildDataSource() {
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .generateUniqueName(true)
                .build();
    }

}
