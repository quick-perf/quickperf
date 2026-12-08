/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// Plain JDBC, so that the schema creation does not depend on the Hibernate ORM properties of a Quarkus version
@ApplicationScoped
public class DatabaseInitialization {

    @Inject
    DataSource dataSource;

    void onStart(@Observes StartupEvent event) throws SQLException {
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("create table if not exists team (id bigint primary key, name varchar(100))");
            statement.execute("create table if not exists player (id bigint primary key, name varchar(100), team_id bigint)");
            statement.execute("merge into team (id, name) values (1, 'Team 1'), (2, 'Team 2')");
            statement.execute("merge into player (id, name, team_id) values (1, 'Player 1', 1), (2, 'Player 2', 2)");
        }
    }

}
