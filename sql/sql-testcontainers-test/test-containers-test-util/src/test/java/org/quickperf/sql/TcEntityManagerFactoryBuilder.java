/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.apache.commons.dbcp.BasicDataSource;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.quickperf.sql.config.HibernateConfigBuilder;
import org.quickperf.sql.config.PersistenceUnitInfoBuilder;
import org.testcontainers.containers.JdbcDatabaseContainer;

import javax.persistence.EntityManagerFactory;
import javax.persistence.spi.PersistenceProvider;
import javax.persistence.spi.PersistenceUnitInfo;
import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Properties;

import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

public class TcEntityManagerFactoryBuilder {

    private TcEntityManagerFactoryBuilder() { }

    public static EntityManagerFactory build(String dialect, JdbcDatabaseContainer jdbcDatabaseContainer) {
        PersistenceProvider persistenceProvider = new HibernatePersistenceProvider();
        PersistenceUnitInfo info = buildPersistenceUnitInfo(dialect, jdbcDatabaseContainer);
        return persistenceProvider.createContainerEntityManagerFactory(info, new HashMap<>());
    }

    private static PersistenceUnitInfo buildPersistenceUnitInfo(String dialect, JdbcDatabaseContainer jdbcDatabaseContainer) {
        DataSource baseDataSource = TestContainerDatasourceBuilder.aDataSource().buildFrom(jdbcDatabaseContainer);
        ProxyDataSource proxyDataSource = aDataSourceBuilder()
                                         .buildProxy(baseDataSource);
        Properties hibernateProperties = HibernateConfigBuilder.anHibernateConfig().build(dialect);
        return PersistenceUnitInfoBuilder.aPersistenceUnitInfo()
                .build(   proxyDataSource
                        , hibernateProperties
                        , Book.class);
    }

    private static class TestContainerDatasourceBuilder {

        private TestContainerDatasourceBuilder() { }

        public static TestContainerDatasourceBuilder aDataSource() {
            return new TestContainerDatasourceBuilder();
        }

        public DataSource buildFrom(JdbcDatabaseContainer jdbc) {
            BasicDataSource dataSource = new BasicDataSource();
            dataSource.setDriverClassName(jdbc.getDriverClassName());
            dataSource.setUrl(jdbc.getJdbcUrl());
            dataSource.setUsername(jdbc.getUsername());
            dataSource.setPassword(jdbc.getPassword());
            dataSource.setMaxActive(4);
            dataSource.setPoolPreparedStatements(true);
            return dataSource;
        }

    }

}
