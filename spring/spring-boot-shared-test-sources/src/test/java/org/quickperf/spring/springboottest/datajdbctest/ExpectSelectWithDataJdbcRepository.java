/*
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 *
 * Copyright 2019-2022 the original author or authors.
 */
package org.quickperf.spring.springboottest.datajdbctest;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootGeneration.QuickPerfTest
@SpringBootGeneration.DataJdbcTest
@Sql(statements = {
        "CREATE TABLE IF NOT EXISTS PLAYER_DATA_JDBC_REPOSITORY_TEST (id BIGINT PRIMARY KEY, name VARCHAR(255))",
        "INSERT INTO PLAYER_DATA_JDBC_REPOSITORY_TEST VALUES (1, 'Paul Pogba')",
        "INSERT INTO PLAYER_DATA_JDBC_REPOSITORY_TEST VALUES (2, 'Antoine Griezmann')"
})
public class ExpectSelectWithDataJdbcRepository {

    @Autowired
    private DataJdbcPlayerRepository playerRepository;

    @ExpectSelect(1)
    @Test
    public void execute_two_selects() {

        DataJdbcPlayer player1 = playerRepository.findById(1L).orElseThrow();

        DataJdbcPlayer player2 = playerRepository.findById(2L).orElseThrow();

        assertThat(player1.name()).isEqualTo("Paul Pogba");
        assertThat(player2.name()).isEqualTo("Antoine Griezmann");

    }

}
