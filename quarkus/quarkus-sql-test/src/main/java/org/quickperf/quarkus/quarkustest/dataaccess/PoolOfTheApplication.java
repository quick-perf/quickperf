/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.agroal.api.AgroalDataSource;
import io.agroal.api.configuration.supplier.AgroalDataSourceConfigurationSupplier;
import io.agroal.api.security.NamePrincipal;
import io.agroal.api.security.SimplePassword;
import io.quarkus.runtime.StartupEvent;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;

/**
 * An Agroal pool created by the application itself, and not by Quarkus: no <code>quarkus.datasource</code> property
 * describes it. Its database is an H2 in-memory database of its own, with a stadium table.
 * <p>
 * The pool is created and its table filled at startup, so that a test executes no SQL statement to initialize them.
 * It is closed when the application stops.
 */
@ApplicationScoped
public class PoolOfTheApplication {

    // DB_CLOSE_DELAY=-1: the database outlives a restart of the application in the same JVM, under continuous testing
    private static final String JDBC_URL = "jdbc:h2:mem:quickperf_dataaccess_pool;DB_CLOSE_DELAY=-1";

    private AgroalDataSource pool;

    void onStart(@Observes StartupEvent event) throws SQLException {
        // The class of the driver, and not only the URL: DriverManager may not see the driver from the class loader
        // of the application
        pool = AgroalDataSource.from(new AgroalDataSourceConfigurationSupplier()
                .connectionPoolConfiguration(poolConfiguration -> poolConfiguration
                        .maxSize(2)
                        .acquisitionTimeout(Duration.ofSeconds(10))
                        .connectionFactoryConfiguration(connectionFactoryConfiguration -> connectionFactoryConfiguration
                                .jdbcUrl(JDBC_URL)
                                .connectionProviderClass(org.h2.Driver.class)
                                .principal(new NamePrincipal("sa"))
                                .credential(new SimplePassword("")))));
        try (Connection connection = pool.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("create table if not exists stadium (id bigint primary key, name varchar(100))");
            statement.execute("merge into stadium (id, name) values (1, 'Stadium 1'), (2, 'Stadium 2')");
        }
    }

    public AgroalDataSource getPool() {
        return pool;
    }

    @PreDestroy
    void closeThePool() {
        if (pool != null) {
            pool.close();
        }
    }

}
