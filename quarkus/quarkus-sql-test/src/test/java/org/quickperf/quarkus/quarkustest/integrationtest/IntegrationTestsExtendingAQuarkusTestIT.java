/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.integrationtest;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.integrationtest.QuarkusTestExtendedByIntegrationTestsTest.PlayerResourceTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests extending a <code>@QuarkusTest</code> class whose test methods have QuickPerf annotations, as the
 * Quarkus project template creates them. The test methods are those of the <code>@QuarkusTest</code> class: QuickPerf
 * applies their annotations, and the annotations of the class declaring them. It records no SQL statement of the
 * packaged application.
 * <p>
 * The <code>@QuarkusTest</code> annotation of the extended class also registers QuarkusTestExtension: when a test
 * fails, it stops the packaged application, and Quarkus launches it again for the next test (see
 * IntegrationTestScenarios).
 */
@DisableQuickPerf
public class IntegrationTestsExtendingAQuarkusTestIT {

    private static final String TWO_SELECTS_EXPECTED = "call_an_endpoint_executing_two_selects_expecting_two";

    private static final String NO_QUICKPERF_ANNOTATION = "call_an_endpoint";

    // The tests of PlayerResourceTest annotated with @DisabledOnIntegrationTest
    private static final String[] TESTS_DISABLED_ON_INTEGRATION_TESTS
            = { "call_an_endpoint_executing_two_selects_expecting_two_disabled_on_integration_tests"
              , "call_an_endpoint_executing_two_selects_expecting_one_disabled_on_integration_tests" };

    @QuarkusIntegrationTest
    public static class PlayerResourceIT extends PlayerResourceTest { }

    // QuickPerf reads the class annotations of the class declaring the test method, PlayerResourceTest
    @DisableQuickPerf
    @QuarkusIntegrationTest
    public static class PlayerResourceDisablingQuickPerfIT extends PlayerResourceTest { }

    // Executed with -DdisableQuickPerf=true
    @QuarkusIntegrationTest
    public static class PlayerResourceWithQuickPerfDisabledBySystemPropertyIT extends PlayerResourceTest { }

    // The overriding method does not inherit the annotations of the overridden one: QuickPerf applies only the global
    // annotations to it, @ExpectMaxDelete(0)
    @QuarkusIntegrationTest
    public static class PlayerResourceOverridingTheTestMethodIT extends PlayerResourceTest {

        @Test
        @Override
        public void call_an_endpoint_executing_two_selects_expecting_two() {
            super.call_an_endpoint_executing_two_selects_expecting_two();
        }

    }

    @Test
    public void should_apply_the_quickperf_annotations_of_the_extended_quarkus_test() {
        ScenarioResult result = IntegrationTestScenarios.run(PlayerResourceIT.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf(TWO_SELECTS_EXPECTED))
                .contains("[PERF] You may think that <2> select statements were sent to the database")
                .contains("But there is in fact <0>...")
                .contains("* In a @QuarkusIntegrationTest, which tests the packaged application, native or not: the"
                        + " application runs in another process.");
        assertThat(result.isSuccessful(NO_QUICKPERF_ANNOTATION)).as(result.toString()).isTrue();
    }

    @Test
    public void should_not_execute_the_tests_disabled_on_integration_tests() {
        ScenarioResult result = IntegrationTestScenarios.run(PlayerResourceIT.class);
        for (String testDisabledOnIntegrationTests : TESTS_DISABLED_ON_INTEGRATION_TESTS) {
            assertThat(result.isSuccessful(testDisabledOnIntegrationTests)).as(result.toString()).isFalse();
            assertThat(result.getFailureOf(testDisabledOnIntegrationTests))
                    .contains("Skipped: QuickPerf records no SQL statement of the packaged application");
        }
    }

    // Documents a limit: QuickPerf ignores @DisableQuickPerf on the integration test class
    @Test
    public void should_apply_the_quickperf_annotations_of_the_extended_quarkus_test_despite_disable_quickperf_on_the_class() {
        ScenarioResult result = IntegrationTestScenarios.run(PlayerResourceDisablingQuickPerfIT.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf(TWO_SELECTS_EXPECTED))
                .contains("[PERF] You may think that <2> select statements were sent to the database")
                .contains("But there is in fact <0>...");
    }

    @Test
    public void should_not_apply_the_quickperf_annotations_with_quickperf_disabled_by_the_system_property() {
        ScenarioResult result = IntegrationTestScenarios.runWithQuickPerfDisabledBySystemProperty(
                PlayerResourceWithQuickPerfDisabledBySystemPropertyIT.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(0);
        assertThat(result.isSuccessful(TWO_SELECTS_EXPECTED)).as(result.toString()).isTrue();
    }

    @Test
    public void should_not_apply_the_quickperf_annotations_of_an_overridden_test_method() {
        ScenarioResult result = IntegrationTestScenarios.run(PlayerResourceOverridingTheTestMethodIT.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(4);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(0);
        assertThat(result.isSuccessful(TWO_SELECTS_EXPECTED)).as(result.toString()).isTrue();
    }

}
