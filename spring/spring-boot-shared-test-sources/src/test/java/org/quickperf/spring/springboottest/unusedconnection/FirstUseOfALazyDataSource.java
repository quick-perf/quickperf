/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.unusedconnection;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectAllConnectionsUsed;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;

import javax.sql.DataSource;

/**
 * Before the connection of the select, Spring takes another connection from the target data source, only to read its
 * default auto-commit mode and isolation level.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@ExpectAllConnectionsUsed
public class FirstUseOfALazyDataSource {

    @Autowired
    private DataSource dataSource;

    @Test
    void should_execute_a_select() {
        DataSource lazyDataSource = new LazyConnectionDataSourceProxy(dataSource);
        new JdbcTemplate(lazyDataSource).execute("select 1");
    }

}
