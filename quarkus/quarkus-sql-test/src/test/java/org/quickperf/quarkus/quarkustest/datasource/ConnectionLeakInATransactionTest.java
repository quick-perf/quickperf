/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.datasource;

import io.agroal.api.AgroalDataSource;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.jpa.entity.Team;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

// Hibernate ORM keeps the connection of a transaction open until the end of the transaction, which can follow the end of
// the test method
@DisableQuickPerf
public class ConnectionLeakInATransactionTest {

    private static final String CONNECTION_LEAK = "[PERF] Database connection leak";

    // Not given back to the pool in an @AfterEach method: QuickPerf looks for the leaks of these tests after it
    private static Connection getAConnectionOutsideTheTransaction(AgroalDataSource dataSource) {
        return QuarkusTransaction.suspendingExisting().call(dataSource::getConnection);
    }

    private static void close(Connection leakedConnection) throws SQLException {
        if (leakedConnection != null) {
            leakedConnection.close();
        }
    }

    @QuarkusTest
    public static class TransactionEndedInAfterEach {

        private static Connection leakedConnection;

        @Inject
        AgroalDataSource dataSource;

        @Inject
        EntityManager entityManager;

        @BeforeEach
        public void beginTheTransaction() {
            QuarkusTransaction.begin();
        }

        @AfterEach
        public void rollBackTheTransaction() {
            QuarkusTransaction.rollback();
        }

        @AfterAll
        public static void closeTheLeakedConnection() throws SQLException {
            close(leakedConnection);
        }

        @ExpectNoConnectionLeak
        @Test
        public void select_with_hibernate_orm() {
            entityManager.createQuery("select t from Team t", Team.class).getResultList();
        }

        @ExpectNoConnectionLeak
        @Test
        public void insert_with_hibernate_orm() {
            Team team = new Team();
            team.id = 1_000L;
            team.name = "Team of a transaction rolled back";
            entityManager.persist(team);
            entityManager.flush();
        }

        @ExpectNoConnectionLeak
        @Test
        public void leak_a_connection_outside_the_transaction() {
            leakedConnection = getAConnectionOutsideTheTransaction(dataSource);
        }

        // Agroal closes it when the transaction is rolled back
        @ExpectNoConnectionLeak
        @Test
        public void get_a_connection_without_closing_it() throws SQLException {
            dataSource.getConnection();
        }

    }

    @Test
    public void should_not_report_the_connection_of_a_transaction_ended_in_an_after_each_method() {
        ScenarioResult result = QuarkusScenarios.run(TransactionEndedInAfterEach.class);
        assertThat(result.isSuccessful("select_with_hibernate_orm")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("insert_with_hibernate_orm")).as(result.toString()).isTrue();
    }

    @Test
    public void should_report_a_connection_still_open_after_the_transaction_ended_in_an_after_each_method() {
        ScenarioResult result = QuarkusScenarios.run(TransactionEndedInAfterEach.class);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
        assertThat(result.getFailureOf("leak_a_connection_outside_the_transaction")).contains(CONNECTION_LEAK);
        assertThat(result.getFailureOf("get_a_connection_without_closing_it")).contains(CONNECTION_LEAK);
    }

    // The tests do not end the transaction: Quarkus rolls it back when it ends the request scope of the test
    @QuarkusTest
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    public static class TransactionEndedWithTheRequestScope {

        private static Connection leakedConnection;

        @Inject
        AgroalDataSource dataSource;

        @Inject
        EntityManager entityManager;

        // Fails if the transaction of the previous test is still active
        @BeforeEach
        public void beginTheTransaction() {
            QuarkusTransaction.begin();
        }

        @AfterAll
        public static void closeTheLeakedConnection() throws SQLException {
            close(leakedConnection);
        }

        @ExpectNoConnectionLeak
        @Order(1)
        @Test
        public void leak_a_connection_outside_the_transaction() {
            leakedConnection = getAConnectionOutsideTheTransaction(dataSource);
        }

        @ExpectNoConnectionLeak
        @Order(2)
        @Test
        public void select_with_hibernate_orm() {
            entityManager.createQuery("select t from Team t", Team.class).getResultList();
        }

    }

    @Test
    public void should_not_report_the_connection_of_a_transaction_ended_with_the_request_scope() {
        ScenarioResult result = QuarkusScenarios.run(TransactionEndedWithTheRequestScope.class);
        assertThat(result.isSuccessful("select_with_hibernate_orm")).as(result.toString()).isTrue();
    }

    @Test
    public void should_report_a_connection_still_open_after_the_transaction_ended_with_the_request_scope() {
        ScenarioResult result = QuarkusScenarios.run(TransactionEndedWithTheRequestScope.class);
        assertThat(result.getFailureOf("leak_a_connection_outside_the_transaction")).contains(CONNECTION_LEAK);
    }

    @QuarkusTest
    @TestTransaction
    public static class ConnectionsOfATestTransaction {

        @Inject
        AgroalDataSource dataSource;

        @Inject
        EntityManager entityManager;

        @ExpectNoConnectionLeak
        @Test
        public void select_with_hibernate_orm() {
            entityManager.createQuery("select t from Team t", Team.class).getResultList();
        }

        @ExpectNoConnectionLeak
        @Test
        public void get_a_connection_without_closing_it() throws SQLException {
            dataSource.getConnection();
        }

    }

    @Test
    public void should_not_report_the_connection_of_hibernate_orm_in_a_test_transaction() {
        ScenarioResult result = QuarkusScenarios.run(ConnectionsOfATestTransaction.class);
        assertThat(result.isSuccessful("select_with_hibernate_orm")).as(result.toString()).isTrue();
    }

    // Agroal closes the connection when Quarkus rolls the test transaction back, but the tested code has to close it: the
    // same code leaks the connection outside a transaction
    @Test
    public void should_report_a_connection_that_the_tested_code_lets_the_pool_close_at_the_end_of_the_transaction() {
        ScenarioResult result = QuarkusScenarios.run(ConnectionsOfATestTransaction.class);
        assertThat(result.getFailureOf("get_a_connection_without_closing_it")).contains(CONNECTION_LEAK);
    }

}
