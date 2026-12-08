/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.integrationtest;

import io.quarkus.test.junit.DisabledOnIntegrationTest;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * The Quarkus project template creates a <code>XxxIT</code> class extending the <code>XxxTest</code> class and
 * annotated with <code>@QuarkusIntegrationTest</code>: the integration tests of IntegrationTestsExtendingAQuarkusTestIT
 * extend PlayerResourceTest. The <code>@QuarkusTest</code> verifies the QuickPerf annotations of all its tests, those
 * annotated with <code>@DisabledOnIntegrationTest</code> included.
 */
@DisableQuickPerf
public class QuarkusTestExtendedByIntegrationTestsTest {

    // GET /players executes two select statements
    @QuarkusTest
    public static class PlayerResourceTest {

        @ExpectSelect(2)
        @Test
        public void call_an_endpoint_executing_two_selects_expecting_two() {
            given().when().get("/players").then().statusCode(200);
        }

        // Quarkus skips the tests annotated with @DisabledOnIntegrationTest in the integration tests extending it
        @DisabledOnIntegrationTest("QuickPerf records no SQL statement of the packaged application")
        @ExpectSelect(2)
        @Test
        public void call_an_endpoint_executing_two_selects_expecting_two_disabled_on_integration_tests() {
            given().when().get("/players").then().statusCode(200);
        }

        @DisabledOnIntegrationTest("QuickPerf records no SQL statement of the packaged application")
        @ExpectSelect(1)
        @Test
        public void call_an_endpoint_executing_two_selects_expecting_one_disabled_on_integration_tests() {
            given().when().get("/players").then().statusCode(200);
        }

        @Test
        public void call_an_endpoint() {
            given().when().get("/players").then().statusCode(200);
        }

    }

    @Test
    public void should_verify_the_quickperf_annotations_of_the_quarkus_test() {
        ScenarioResult result = QuarkusScenarios.run(PlayerResourceTest.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.isSuccessful("call_an_endpoint_executing_two_selects_expecting_two"))
                .as(result.toString()).isTrue();
        assertThat(result.isSuccessful("call_an_endpoint")).as(result.toString()).isTrue();
    }

    // The integration tests skip them, but not the @QuarkusTest
    @Test
    public void should_verify_the_quickperf_annotations_of_the_tests_disabled_on_integration_tests() {
        ScenarioResult result = QuarkusScenarios.run(PlayerResourceTest.class);
        String twoExpected = "call_an_endpoint_executing_two_selects_expecting_two_disabled_on_integration_tests";
        assertThat(result.isSuccessful(twoExpected)).as(result.toString()).isTrue();
        String oneExpected = "call_an_endpoint_executing_two_selects_expecting_one_disabled_on_integration_tests";
        assertThat(result.getFailureOf(oneExpected))
                .contains("[PERF] You may think that <1> select statement was sent to the database")
                .contains("But there are in fact <2>...");
    }

}
