/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

import org.apache.commons.dbcp.BasicDataSource;

import javax.sql.DataSource;
import java.util.concurrent.ThreadLocalRandom;

public class MemoryDataSourceBuilder {

    private MemoryDataSourceBuilder() { }

    public static MemoryDataSourceBuilder aDataSource() {
        return new MemoryDataSourceBuilder();
    }

    public DataSource build() {
        int randomInt = Math.abs(ThreadLocalRandom.current().nextInt());
        String url = "jdbc:h2:mem:test" + randomInt;
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl(url);
        dataSource.setUsername("qp");
        dataSource.setPassword("");
        dataSource.setMaxActive(4);
        dataSource.setPoolPreparedStatements(true);
        return dataSource;
    }

}
