/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.jpa.entity.Team;
import org.quickperf.sql.annotation.ExpectInsert;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

// The SQL statements executed in a test transaction are counted, although Quarkus rolls the transaction back at the
// end of the test
@DisableQuickPerf
public class TestTransactionTest {

    @QuarkusTest
    public static class StatementsOfATestTransaction {

        // The two tests insert the same team: the second one would fail on the primary key if the transaction of the
        // first one was not rolled back. Rolled back, the team is not seen by the other scenarios either
        private static final long TEAM_ID = 1_000L;

        @Inject
        EntityManager entityManager;

        @TestTransaction
        @ExpectInsert(1)
        @ExpectSelect(1)
        @Test
        public void insert_then_count_the_teams_in_a_test_transaction() {
            insertATeam();
            Long teamCount = entityManager.createQuery("select count(t) from Team t", Long.class).getSingleResult();
            assertThat(teamCount).isEqualTo(3L);
        }

        @TestTransaction
        @ExpectInsert(0)
        @Test
        public void insert_a_team_in_a_test_transaction_expecting_no_insert() {
            insertATeam();
        }

        // Flushed: Hibernate ORM would not send the insert statement of a transaction rolled back without a flush
        private void insertATeam() {
            Team team = new Team();
            team.id = TEAM_ID;
            team.name = "Team of a test transaction";
            entityManager.persist(team);
            entityManager.flush();
        }

    }

    @Test
    public void should_count_the_statements_executed_in_a_test_transaction() {
        ScenarioResult result = QuarkusScenarios.run(StatementsOfATestTransaction.class);
        assertThat(result.isSuccessful("insert_then_count_the_teams_in_a_test_transaction"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_fail_if_a_test_transaction_executes_an_unexpected_insert() {
        ScenarioResult result = QuarkusScenarios.run(StatementsOfATestTransaction.class);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("insert_a_team_in_a_test_transaction_expecting_no_insert"))
                .contains("[PERF] Expected number of INSERT statements <0> but is <1>.");
    }

}
