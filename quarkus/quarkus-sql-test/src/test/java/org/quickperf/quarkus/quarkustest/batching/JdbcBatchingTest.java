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
import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import org.hibernate.Version;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.quickperf.TestExecutionContext;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.perfrecording.PerfRecord;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.dataaccess.PlayerRepository;
import org.quickperf.quarkus.quarkustest.jpa.entity.Player;
import org.quickperf.quarkus.quarkustest.jpa.entity.Team;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.SqlRecorder;
import org.quickperf.sql.SqlRecorderRegistry;
import org.quickperf.sql.annotation.ExpectInsert;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.batch.WebRequest;
import org.quickperf.sql.framework.QuarkusSuggestion;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import static io.restassured.RestAssured.given;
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

    // Four insert statements: a batch of three statements, then a batch of one statement, which @ExpectJdbcBatching
    // accepts: only the largest batch must have the expected size, and the same statement can be sent twice in a row in
    // smaller batches. With the default batch size of Hibernate ORM 8 (15), a single batch of four statements would fail
    // the scenarios.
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

    @QuarkusTest
    @TestProfile(StatementBatchSizeOfThree.class)
    public static class BatchesOfOneStatement {

        @Inject
        EntityManager entityManager;

        @Inject
        PlayerRepository playerRepository;

        @ExpectJdbcBatching
        @TestTransaction
        @Test
        public void persist_and_flush_each_player_with_panache() {
            for (long id = 1061; id < 1064; id++) {
                playerRepository.persistAndFlush(player(id));
            }
        }

        @ExpectJdbcBatching
        @TestTransaction
        @Test
        public void persist_the_players_together_with_panache() {
            playerRepository.persist(Arrays.asList(player(1071), player(1072), player(1073)));
            playerRepository.flush();
        }

        @ExpectJdbcBatching
        @TestTransaction
        @Test
        public void persist_teams_and_players_in_turn() {
            persistTeamsAndPlayersInTurn(entityManager, 1081);
        }

        // Quarkus orders the update statements by default
        @ExpectJdbcBatching
        @TestTransaction
        @Test
        public void update_teams_and_players_in_turn() {
            for (long id = 1; id <= 2; id++) {
                entityManager.find(Team.class, id).name = "New name";
                entityManager.find(Player.class, id).name = "New name";
            }
            entityManager.flush();
        }

    }

    public static class OrderedInserts implements QuarkusTestProfile {

        @Override
        public Map<String, String> getConfigOverrides() {
            Map<String, String> properties = new HashMap<>();
            properties.put("quarkus.hibernate-orm.jdbc.statement-batch-size", "3");
            properties.put("quarkus.hibernate-orm.unsupported-properties.\"hibernate.order_inserts\"", "true");
            return properties;
        }

    }

    @QuarkusTest
    @TestProfile(OrderedInserts.class)
    public static class HibernateOrmWithOrderedInserts {

        @Inject
        EntityManager entityManager;

        @ExpectJdbcBatching
        @TestTransaction
        @Test
        public void persist_teams_and_players_in_turn() {
            persistTeamsAndPlayersInTurn(entityManager, 1091);
        }

    }

    // Two web requests cannot share a JDBC batch. Quarkus often processes them on the same thread
    @QuarkusTest
    @TestProfile(StatementBatchSizeOfZero.class)
    public static class WebRequests {

        @Inject
        DataSource dataSource;

        @Inject
        PlayerService playerService;

        @ExpectJdbcBatching
        @Test
        public void two_requests_adding_a_player() {
            addPlayers(1101, 1);
            addPlayers(1102, 1);
        }

        @ExpectInsert(2)
        @Test
        public void two_requests_adding_a_player_expecting_two_inserts() {
            addPlayers(1111, 1);
            addPlayers(1112, 1);
        }

        @ExpectJdbcBatching
        @Test
        public void one_request_adding_two_players() {
            addPlayers(1121, 2);
        }

        @ExpectJdbcBatching
        @Test
        public void two_calls_of_the_service() {
            playerService.addPlayer(1131);
            playerService.addPlayer(1132);
        }

        // QuickPerf keeps the executions until the end of the test
        @Test
        public void an_execution_does_not_keep_the_request() {
            ExecutionRecorder recorder = recordTheSqlOf(() -> addPlayers(1141, 1));
            assertThat(recorder.executions).isNotEmpty();
            assertThat(recorder.requests).doesNotContainNull();
            assertThat(recorder.executions).extracting(ExecutionRecorder::requestOf).containsOnlyNulls();
        }

        // Two tasks can use two threads: this test compares the requests, because the statements are counted per thread
        @Test
        public void the_tasks_of_the_managed_executor_belong_to_their_request() {
            List<Object> requestOfTwoTasks = recordTheSqlOf(() -> addPlayers("1151/2/in-tasks")).requests;
            List<Object> anotherRequest = recordTheSqlOf(() -> addPlayers("1161/1/in-tasks")).requests;
            assertThat(requestOfTwoTasks).hasSize(2).doesNotContainNull();
            assertThat(new HashSet<>(requestOfTwoTasks)).hasSize(1);
            assertThat(anotherRequest).isNotEmpty().doesNotContainNull().doesNotContainAnyElementsOf(requestOfTwoTasks);
        }

        private static ExecutionRecorder recordTheSqlOf(Runnable request) {
            ExecutionRecorder recorder = new ExecutionRecorder();
            SqlRecorderRegistry.INSTANCE.register(recorder);
            try {
                request.run();
            } finally {
                SqlRecorderRegistry.unregister(recorder);
            }
            return recorder;
        }

        private static void addPlayers(long firstId, int numberOfPlayers) {
            addPlayers(firstId + "/" + numberOfPlayers);
        }

        private static void addPlayers(String path) {
            given().when().post("/players/" + path).then().statusCode(204);
        }

        // The other scenarios see the initial players only
        @AfterEach
        void deleteTheAddedPlayers() throws SQLException {
            try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
                statement.executeUpdate("delete from player where id > 1100");
            }
        }

    }

    private static class ExecutionRecorder implements SqlRecorder<PerfRecord> {

        private final List<ExecutionInfo> executions = new CopyOnWriteArrayList<>();

        private final List<Object> requests = new CopyOnWriteArrayList<>();

        @Override
        public void addQueryExecution(ExecutionInfo executionInfo, List<QueryInfo> queries) {
            executions.add(executionInfo);
            requests.add(requestOf(executionInfo));
        }

        private static Object requestOf(ExecutionInfo executionInfo) {
            return executionInfo.getCustomValue(WebRequest.CUSTOM_VALUE, Object.class);
        }

        @Override
        public void startRecording(TestExecutionContext testExecutionContext) {}

        @Override
        public void stopRecording(TestExecutionContext testExecutionContext) {}

        @Override
        public PerfRecord findRecord(TestExecutionContext testExecutionContext) {
            return null;
        }

        @Override
        public void cleanResources() {}

    }

    private static void persistPlayers(EntityManager entityManager, long firstId, int numberOfPlayers) {
        for (long id = firstId; id < firstId + numberOfPlayers; id++) {
            entityManager.persist(player(id));
        }
        // Hibernate ORM would not send the insert statements of a transaction rolled back without a flush
        entityManager.flush();
    }

    private static void persistTeamsAndPlayersInTurn(EntityManager entityManager, long firstId) {
        for (long id = firstId; id < firstId + 3; id++) {
            Team team = new Team();
            team.id = id;
            team.name = "Team " + id;
            entityManager.persist(team);
            entityManager.persist(player(id));
        }
        entityManager.flush();
    }

    // The identifiers of the players are assigned by the application: Hibernate ORM can batch the insert statements,
    // which it does not do with an IDENTITY generator
    private static Player player(long id) {
        Player player = new Player();
        player.id = id;
        player.name = "Player " + id;
        return player;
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
                .contains("[PERF] Expected batch size <3> but is <0>. Not batched:" + System.lineSeparator()
                        + "\t* insert into player");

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

    @Test
    public void should_give_the_advice_for_quarkus_if_each_batch_holds_one_statement() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(BatchesOfOneStatement.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(hibernateGroupsTheInsertsByDefault() ? 1 : 2);
        assertThat(result.getFailureOf("persist_and_flush_each_player_with_panache"))
                .contains("Is there a flush(), a persistAndFlush() or a transaction for each row?")
                .contains("persist(Iterable) can group these INSERTs.")
                .doesNotContain("saveAndFlush()");
        assertThat(result.isSuccessful("persist_the_players_together_with_panache")).as(result.toString()).isTrue();
        if (hibernateGroupsTheInsertsByDefault()) {
            assertThat(result.isSuccessful("persist_teams_and_players_in_turn")).as(result.toString()).isTrue();
        } else {
            assertThat(result.getFailureOf("persist_teams_and_players_in_turn"))
                    .contains("quarkus.hibernate-orm.unsupported-properties.\"hibernate.order_inserts\"=true can group these INSERTs")
                    .doesNotContain("hibernate.order_updates");
        }
        assertThat(result.isSuccessful("update_teams_and_players_in_turn")).as(result.toString()).isTrue();

    }

    // The graph-based action queue of Hibernate ORM 8 (Quarkus 4.0) does not need hibernate.order_inserts
    private static boolean hibernateGroupsTheInsertsByDefault() {
        String version = Version.getVersionString();
        return Integer.parseInt(version.substring(0, version.indexOf('.'))) >= 8;
    }

    @Test
    public void should_pass_if_quarkus_orders_the_insert_statements_with_the_advised_property() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(HibernateOrmWithOrderedInserts.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(1);
        assertThat(result.isSuccessful("persist_teams_and_players_in_turn")).as(result.toString()).isTrue();

    }

    @Test
    public void should_tell_apart_the_web_requests() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(WebRequests.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(6);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
        assertThat(result.isSuccessful("an_execution_does_not_keep_the_request")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("the_tasks_of_the_managed_executor_belong_to_their_request")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("two_requests_adding_a_player")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("two_requests_adding_a_player_expecting_two_inserts")).as(result.toString()).isTrue();
        assertThat(result.getFailureOf("one_request_adding_two_players")).contains("[PERF] JDBC batching is disabled.");
        assertThat(result.getFailureOf("two_calls_of_the_service")).contains("[PERF] JDBC batching is disabled.");

    }

}
