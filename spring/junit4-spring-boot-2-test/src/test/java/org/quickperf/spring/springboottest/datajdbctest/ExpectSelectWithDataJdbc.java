/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.datajdbctest;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.quickperf.spring.junit4.QuickPerfSpringRunner;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(QuickPerfSpringRunner.class)
@DataJdbcTest
@Sql(statements = {
        "CREATE TABLE IF NOT EXISTS PLAYER_DATA_JDBC_TEST (id BIGINT PRIMARY KEY, name VARCHAR(255))",
        "INSERT INTO PLAYER_DATA_JDBC_TEST VALUES (1, 'Paul Pogba')",
        "INSERT INTO PLAYER_DATA_JDBC_TEST VALUES (2, 'Antoine Griezmann')"
})
public class ExpectSelectWithDataJdbc {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @ExpectSelect(1)
    @Test
    public void execute_two_selects() {

        java.util.List<java.util.Map<String, Object>> player1 =
                jdbcTemplate.queryForList("SELECT id, name FROM PLAYER_DATA_JDBC_TEST WHERE id = 1");

        java.util.List<java.util.Map<String, Object>> player2 =
                jdbcTemplate.queryForList("SELECT id, name FROM PLAYER_DATA_JDBC_TEST WHERE id = 2");

        assertThat(player1).hasSize(1);
        assertThat(player2).hasSize(1);

    }

}
