/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.devservices;

import io.quarkus.reactive.datasource.ReactiveDataSource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.vertx.mutiny.sqlclient.Pool;
import io.vertx.mutiny.sqlclient.Row;
import io.vertx.mutiny.sqlclient.RowSet;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.quarkus.quarkustest.devservices.PostgreSqlDevServicesProfile.DATA_SOURCE_NAME;
import static org.quickperf.quarkus.quarkustest.devservices.PostgreSqlDevServicesTest.FUNCTIONAL_ISSUE;
import static org.quickperf.quarkus.quarkustest.devservices.PostgreSqlDevServicesTest.PERF_ISSUE_ONLY;

// A reactive SQL client does not use JDBC: QuickPerf records none of its SQL statements, and its failure message gives
// a reactive data source as a possible cause
@DisableQuickPerf
public class ReactiveDataSourceTest {

    @QuarkusTest
    @TestProfile(PostgreSqlDevServicesProfile.class)
    public static class SelectWithAReactiveSqlClient {

        // The Mutiny API of the Vert.x SQL client: the same with Vert.x 4 (Quarkus 3) and Vert.x 5 (Quarkus 4).
        // Not an injected @ReactiveDataSource(DATA_SOURCE_NAME): Quarkus adds the test classes to each application it
        // builds for the tests, and the data source only exists in the application of the test profile
        @Inject
        @Any
        Instance<Pool> pools;

        @ExpectSelect(1)
        @Test
        public void select_with_a_reactive_sql_client_expecting_one_select() {
            Pool pool = pools.select(new ReactiveDataSource.ReactiveDataSourceLiteral(DATA_SOURCE_NAME)).get();
            RowSet<Row> rows = pool.query("select 1").execute().await().indefinitely();
            assertThat(rows.size()).isEqualTo(1);
        }

    }

    @Test
    public void should_explain_that_the_sql_statements_of_a_reactive_sql_client_are_not_recorded() {
        ScenarioResult result = QuarkusScenarios.run(SelectWithAReactiveSqlClient.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(1);
        // Only the performance issue: QuickPerf also finds no select when the reactive client fails, and then reports
        // the exception of the test as a functional property in the same assertion error
        assertThat(result.getFailureOf("select_with_a_reactive_sql_client_expecting_one_select"))
                .contains("AssertionError: " + PERF_ISSUE_ONLY)
                .doesNotContain(FUNCTIONAL_ISSUE)
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there is in fact <0>...")
                .contains("No SQL execution is detected.")
                .containsIgnoringCase("reactive SQL client");
    }

}
