/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectMaxSelect;
import org.quickperf.sql.annotation.ExpectSelect;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.quarkus.quarkustest.junit.JdbcStatements.executeSelects;

// QuickPerf checks each invocation of a test template on its own: the invocations of the same method pass or fail
// depending on the number of selects each one executes.
// For continuous testing (see QuarkusScenarios and continuous-testing.sh): the display name of an invocation starts with
// the display name of its method, and each test template has at most one failing invocation, continuous testing
// counting one failed invocation per test template
@DisableQuickPerf
public class TestTemplateTest {

    private static final String PARAMETERIZED_TEST = "execute_the_given_number_of_selects_expecting_at_most_two";

    private static final String REPEATED_TEST_PASSING = "execute_one_select_expecting_one";

    private static final String REPEATED_TEST = "execute_as_many_selects_as_the_repetition_number_expecting_two";

    @QuarkusTest
    public static class ParameterizedAndRepeatedTests {

        @Inject
        AgroalDataSource dataSource;

        @ParameterizedTest(name = "{displayName} with {0}")
        @ValueSource(ints = {1, 2, 3})
        @ExpectMaxSelect(2)
        public void execute_the_given_number_of_selects_expecting_at_most_two(int selectNumber) throws SQLException {
            executeSelects(dataSource, selectNumber);
        }

        @RepeatedTest(value = 3, name = RepeatedTest.LONG_DISPLAY_NAME)
        @ExpectSelect(1)
        public void execute_one_select_expecting_one() throws SQLException {
            executeSelects(dataSource, 1);
        }

        @RepeatedTest(value = 2, name = RepeatedTest.LONG_DISPLAY_NAME)
        @ExpectSelect(2)
        public void execute_as_many_selects_as_the_repetition_number_expecting_two(RepetitionInfo repetitionInfo)
                throws SQLException {
            executeSelects(dataSource, repetitionInfo.getCurrentRepetition());
        }

    }

    @Test
    public void should_check_each_invocation_of_a_parameterized_test() {
        ScenarioResult result = QuarkusScenarios.run(ParameterizedAndRepeatedTests.class);
        assertThat(result.getNumberOfTestsOf(PARAMETERIZED_TEST)).as(result.toString()).isEqualTo(3);
        assertThat(result.isSuccessful(PARAMETERIZED_TEST, invocationOfTheParameterizedTestWith(1)))
                .as(result.toString()).isTrue();
        assertThat(result.isSuccessful(PARAMETERIZED_TEST, invocationOfTheParameterizedTestWith(2)))
                .as(result.toString()).isTrue();
        assertThat(result.getFailureOf(PARAMETERIZED_TEST, invocationOfTheParameterizedTestWith(3)))
                .contains("[PERF] You may think that at most <2> select statements were sent to the database")
                .contains("But there are in fact <3>");
    }

    private static String invocationOfTheParameterizedTestWith(int selectNumber) {
        return PARAMETERIZED_TEST + "(int) with " + selectNumber;
    }

    @Test
    public void should_pass_if_each_repetition_of_a_repeated_test_executes_the_expected_number_of_selects() {
        ScenarioResult result = QuarkusScenarios.run(ParameterizedAndRepeatedTests.class);
        assertThat(result.getNumberOfTestsOf(REPEATED_TEST_PASSING)).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailuresOf(REPEATED_TEST_PASSING)).as(result.toString()).isZero();
    }

    @Test
    public void should_check_each_repetition_of_a_repeated_test() {
        ScenarioResult result = QuarkusScenarios.run(ParameterizedAndRepeatedTests.class);
        assertThat(result.getNumberOfTestsOf(REPEATED_TEST)).as(result.toString()).isEqualTo(2);
        assertThat(result.getFailureOf(REPEATED_TEST, repetition(1)))
                .contains("[PERF] You may think that <2> select statements were sent to the database")
                .contains("But there is in fact <1>");
        assertThat(result.isSuccessful(REPEATED_TEST, repetition(2))).as(result.toString()).isTrue();
    }

    // RepeatedTest.LONG_DISPLAY_NAME
    private static String repetition(int repetition) {
        return REPEATED_TEST + "(RepetitionInfo) :: repetition " + repetition + " of 2";
    }

    @Test
    public void should_count_each_invocation_of_a_test_template_as_a_test() {
        ScenarioResult result = QuarkusScenarios.run(ParameterizedAndRepeatedTests.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(8);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
    }

}
