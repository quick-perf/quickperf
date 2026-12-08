/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ProfileConnection;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// QuarkusTestExtension pushes a context of the mocks in its beforeEach callback and pops one in its afterEach callback.
// quick-perf-junit5, registered before it by the autodetection of the extensions, fails a test with an invalid annotation
// value after every beforeEach callback: the context of the test class, holding the mock installed in @BeforeAll, stays
// for the next test. JvmAnnotationsTest checks it for quick-perf-junit6.
@DisableQuickPerf
public class InvalidAnnotationValueTest {

    // The test methods are ordered, and none depends on another one
    @QuarkusTest
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    public static class InvalidStackDepthInAQuarkusTestUsingAMockOfTheClass {

        @Inject
        PlayerService playerService;

        @BeforeAll
        static void install_a_mock_for_every_test_of_the_class() {
            PlayerService mock = new PlayerService() {
                @Override
                public List<String> findPlayersWithTeamName() {
                    return Collections.singletonList("Mocked player");
                }
            };
            QuarkusMock.installMockForType(mock, PlayerService.class);
        }

        @Order(1)
        @Test
        public void use_the_mock_before_the_invalid_stack_depth() {
            assertThat(playerService.findPlayersWithTeamName()).containsExactly("Mocked player");
        }

        @Order(2)
        @ProfileConnection(displayStackTrace = true, stackDepth = -2)
        @Test
        public void invalid_stack_depth() {
        }

        @Order(3)
        @Test
        public void use_the_mock_after_the_invalid_stack_depth() {
            assertThat(playerService.findPlayersWithTeamName()).containsExactly("Mocked player");
        }

    }

    @Test
    public void should_keep_the_mock_of_the_test_class_after_failing_a_test_with_an_invalid_annotation_value() {
        ScenarioResult result = QuarkusScenarios.run(InvalidStackDepthInAQuarkusTestUsingAMockOfTheClass.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("invalid_stack_depth"))
                .contains("The stackDepth of @ProfileConnection should be a positive value");
        assertThat(result.isSuccessful("use_the_mock_before_the_invalid_stack_depth")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("use_the_mock_after_the_invalid_stack_depth")).as(result.toString()).isTrue();
    }

}
