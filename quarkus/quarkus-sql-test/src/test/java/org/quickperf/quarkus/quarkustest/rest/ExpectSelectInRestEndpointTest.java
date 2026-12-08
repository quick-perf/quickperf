/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.rest;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@DisableQuickPerf
public class ExpectSelectInRestEndpointTest {

    // The SQL statements are executed by a worker thread of the HTTP server, not by the test thread
    @QuarkusTest
    public static class ExpectSelectInRestEndpoint {

        @ExpectSelect(2)
        @Test
        public void call_an_endpoint_executing_two_selects_expecting_two() {
            given().when().get("/players").then().statusCode(200);
        }

        @ExpectSelect(1)
        @Test
        public void call_an_endpoint_executing_two_selects_expecting_one() {
            given().when().get("/players").then().statusCode(200);
        }

    }

    @Test
    public void should_count_the_select_statements_executed_by_a_thread_of_the_http_server() {
        ScenarioResult result = QuarkusScenarios.run(ExpectSelectInRestEndpoint.class);
        assertThat(result.isSuccessful("call_an_endpoint_executing_two_selects_expecting_two")).as(result.toString()).isTrue();
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("call_an_endpoint_executing_two_selects_expecting_one"))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>");
    }

}
