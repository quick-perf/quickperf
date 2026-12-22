/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.connectionleak;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;

/**
 * The transaction manager uses the first data source.
 */
class TwoDataSources {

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
