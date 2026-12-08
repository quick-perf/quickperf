/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.integrationtest;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Executed by Failsafe, once the build goal of the Quarkus Maven plugin has packaged the application. A
 * <code>@QuarkusIntegrationTest</code> tests the packaged application, executed in another process: its SQL statements
 * do not go through the JVM of the test, where QuickPerf records them. Continuous testing does not execute the
 * <code>@QuarkusIntegrationTest</code> classes.
 */
@DisableQuickPerf
public class ExpectSelectInQuarkusIntegrationTestIT {

    // GET /players executes two select statements, in the process of the packaged application
    @QuarkusIntegrationTest
    public static class ExpectSelectInQuarkusIntegrationTest {

        @ExpectSelect(1)
        @Test
        public void call_an_endpoint_of_the_packaged_application_expecting_one_select() {
            given().when().get("/players").then().statusCode(200);
        }

        @Test
        public void call_an_endpoint_of_the_packaged_application() {
            given().when().get("/players").then().statusCode(200).body(containsString("Player 1 of Team 1"));
        }

    }

    @Test
    public void should_call_the_packaged_application() {
        ScenarioResult result = IntegrationTestScenarios.run(ExpectSelectInQuarkusIntegrationTest.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.isSuccessful("call_an_endpoint_of_the_packaged_application")).as(result.toString()).isTrue();
    }

    @Test
    public void should_record_no_select_statement_in_a_quarkus_integration_test() {
        ScenarioResult result = IntegrationTestScenarios.run(ExpectSelectInQuarkusIntegrationTest.class);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("call_an_endpoint_of_the_packaged_application_expecting_one_select"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there is in fact <0>...");
    }

    @Test
    public void should_explain_that_the_application_of_a_quarkus_integration_test_runs_in_another_process() {
        ScenarioResult result = IntegrationTestScenarios.run(ExpectSelectInQuarkusIntegrationTest.class);
        assertThat(result.getFailureOf("call_an_endpoint_of_the_packaged_application_expecting_one_select"))
                .contains("No SQL execution is detected.")
                .contains("quick-perf-sql-quarkus proxies the JDBC connections of the Quarkus data sources, in the JVM"
                        + " of the test. QuickPerf records no SQL execution:")
                .contains("* In a @QuarkusIntegrationTest, which tests the packaged application, native or not: the"
                        + " application runs in another process.");
    }

}
