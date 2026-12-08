/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// Select statements executed with plain JDBC, so that their number does not depend on Hibernate ORM
final class JdbcStatements {

    private JdbcStatements() { }

    static void executeSelects(DataSource dataSource, int selectNumber) throws SQLException {
        for (int i = 0; i < selectNumber; i++) {
            executeSelect(dataSource, "select 1");
        }
    }

    static void executeSelect(DataSource dataSource, String select) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(select)) {
            if (!resultSet.next()) {
                throw new IllegalStateException("No row returned by " + select);
            }
        }
    }

}
