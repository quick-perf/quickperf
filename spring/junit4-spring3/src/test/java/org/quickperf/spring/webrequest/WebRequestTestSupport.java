/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.webrequest;

import org.h2.jdbcx.JdbcDataSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

class WebRequestTestSupport {

    private WebRequestTestSupport() { }

    static DataSource aDataSourceWithATeamTable(String databaseName) throws SQLException {
        JdbcDataSource h2DataSource = new JdbcDataSource();
        h2DataSource.setURL("jdbc:h2:mem:" + databaseName + ";DB_CLOSE_DELAY=-1");
        h2DataSource.setUser("qp");
        h2DataSource.setPassword("");
        try (Connection connection = h2DataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("create table Team (name varchar(100))");
        }
        return h2DataSource;
    }

    static void addTeamsInAWebRequest(DataSource dataSource, String... names) throws SQLException {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        try {
            for (String name : names) {
                addTeam(dataSource, name);
            }
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    private static void addTeam(DataSource dataSource, String name) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement("insert into Team (name) values (?)")) {
            statement.setString(1, name);
            statement.executeUpdate();
        }
    }

}
