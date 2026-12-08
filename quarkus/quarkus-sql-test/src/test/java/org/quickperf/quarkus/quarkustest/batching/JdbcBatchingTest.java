/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.batching;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.jpa.entity.Player;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.framework.QuarkusSuggestion;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// The scenarios insert players and roll the insertions back: the other scenarios see the initial players only.
// @ExpectJdbcBatching(batchSize = n) passes when no insert, update or delete statement is recorded: a scenario
// expecting another batch size shows that QuickPerf records the batches of each case.
// The scenarios of Hibernate ORM set quarkus.hibernate-orm.jdbc.statement-batch-size with a test profile. Without the
// property, Hibernate ORM sends the insert statements one by one up to Quarkus 3, and batches them from Quarkus 4 on:
// the H2 dialect of Hibernate ORM 8 gives hibernate.jdbc.batch_size a default value of 15.
@DisableQuickPerf
public class JdbcBatchingTest {

    @QuarkusTest
    public static class JdbcBatching {

        @Inject
        DataSource dataSource;

        @ExpectJdbcBatching(batchSize = 3)
        @Test
        public void insert_three_players_in_a_jdbc_batch() throws SQLException {
            insertThreePlayersInAJdbcBatch(1001);
        }

        @ExpectJdbcBatching(batchSize = 2)
        @Test
        public void insert_three_players_in_a_jdbc_batch_expecting_a_batch_size_of_two() throws SQLException {
            insertThreePlayersInAJdbcBatch(1011);
        }

        private void insertThreePlayersInAJdbcBatch(long firstId) throws SQLException {
            try (Connection connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                try (PreparedStatement insert = connection.prepareStatement(
                        "insert into player (id, name, team_id) values (?, ?, 1)")) {
                    for (long id = firstId; id < firstId + 3; id++) {
                        insert.setLong(1, id);
                        insert.setString(2, "Player " + id);
                        insert.addBatch();
                    }
                    insert.executeBatch();
                } finally {
                    connection.rollback();
                    connection.setAutoCommit(true);
                }
            }
        }

    }

    // 0 disables JDBC batching, as the value 1 does
    public static class StatementBatchSizeOfZero implements QuarkusTestProfile {

        @Override
        public Map<String, String> getConfigOverrides() {
            return Collections.singletonMap("quarkus.hibernate-orm.jdbc.statement-batch-size", "0");
        }

    }

    // A test profile: Quarkus builds and starts the application again
    @QuarkusTest
    @TestProfile(StatementBatchSizeOfZero.class)
    public static class HibernateOrmWithoutJdbcBatching {

        @Inject
        EntityManager entityManager;

        @ExpectJdbcBatching(batchSize = 3)
        @TestTransaction
        @Test
        public void persist_three_players_expecting_a_batch_size_of_three() {
            persistPlayers(entityManager, 1021, 3);
        }

        @ExpectJdbcBatching
        @TestTransaction
        @Test
        public void persist_three_players_expecting_jdbc_batching() {
            persistPlayers(entityManager, 1031, 3);
        }

    }

    public static class StatementBatchSizeOfThree implements QuarkusTestProfile {

        @Override
        public Map<String, String> getConfigOverrides() {
            return Collections.singletonMap("quarkus.hibernate-orm.jdbc.statement-batch-size", "3");
        }

    }

    // Four insert statements: a batch of three statements, then a batch of one statement, whose size @ExpectJdbcBatching
    // does not check, the last batch being smaller. With the default batch size of Hibernate ORM 8 (15), a single batch
    // of four statements would fail the scenarios.
    @QuarkusTest
    @TestProfile(StatementBatchSizeOfThree.class)
    public static class HibernateOrmWithAStatementBatchSizeOfThree {

        @Inject
        EntityManager entityManager;

        @ExpectJdbcBatching(batchSize = 3)
        @TestTransaction
        @Test
        public void persist_four_players_with_a_statement_batch_size_of_three() {
            persistPlayers(entityManager, 1041, 4);
        }

        @ExpectJdbcBatching(batchSize = 2)
        @TestTransaction
        @Test
        public void persist_four_players_expecting_a_batch_size_of_two() {
            persistPlayers(entityManager, 1051, 4);
        }

    }

    // The identifiers of the players are assigned by the application: Hibernate ORM can batch the insert statements,
    // which it does not do with an IDENTITY generator
    private static void persistPlayers(EntityManager entityManager, long firstId, int numberOfPlayers) {
        for (long id = firstId; id < firstId + numberOfPlayers; id++) {
            Player player = new Player();
            player.id = id;
            player.name = "Player " + id;
            entityManager.persist(player);
        }
        // Hibernate ORM would not send the insert statements of a transaction rolled back without a flush
        entityManager.flush();
    }

    @Test
    public void should_pass_if_the_jdbc_batch_has_the_expected_size() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(JdbcBatching.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.isSuccessful("insert_three_players_in_a_jdbc_batch")).as(result.toString()).isTrue();

    }

    @Test
    public void should_fail_if_the_jdbc_batch_has_another_size() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(JdbcBatching.class);

        // THEN
        assertThat(result.getFailureOf("insert_three_players_in_a_jdbc_batch_expecting_a_batch_size_of_two"))
                .contains("[PERF] Expected batch size <2> but is <3>.");

    }

    @Test
    public void should_fail_if_hibernate_orm_does_not_batch_the_insert_statements_expecting_a_batch_size() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(HibernateOrmWithoutJdbcBatching.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
        assertThat(result.getFailureOf("persist_three_players_expecting_a_batch_size_of_three"))
                .contains("[PERF] Expected batch size <3> but is <0>.");

    }

    @Test
    public void should_give_the_advice_for_quarkus_if_hibernate_orm_does_not_batch_the_insert_statements() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(HibernateOrmWithoutJdbcBatching.class);

        // THEN
        assertThat(result.getFailureOf("persist_three_players_expecting_jdbc_batching"))
                .contains("[PERF] JDBC batching is disabled." + System.lineSeparator()
                        + QuarkusSuggestion.BATCHING.getMessage())
                .contains("quarkus.hibernate-orm.jdbc.statement-batch-size")
                // Neither the advice for Spring Boot nor the one for Hibernate ORM without Quarkus
                .doesNotContain("spring.jpa")
                .doesNotContain("hibernate.jdbc.batch_size");

    }

    @Test
    public void should_pass_if_hibernate_orm_batches_the_insert_statements_with_the_statement_batch_size_of_quarkus() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(HibernateOrmWithAStatementBatchSizeOfThree.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.isSuccessful("persist_four_players_with_a_statement_batch_size_of_three"))
                .as(result.toString()).isTrue();

    }

    @Test
    public void should_fail_if_the_batches_of_hibernate_orm_have_another_size() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(HibernateOrmWithAStatementBatchSizeOfThree.class);

        // THEN
        assertThat(result.getFailureOf("persist_four_players_expecting_a_batch_size_of_two"))
                .contains("[PERF] Expected batch size <2> but is <3>.");

    }

}
