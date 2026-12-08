/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.jvm;

import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.jvm.jfr.annotation.ExpectNoJvmIssue;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// The JVM annotations needing a dedicated JVM, of quick-perf-jvm-annotations (@HeapSize) and of
// quick-perf-jfr-annotations (@ExpectNoJvmIssue), on a @QuarkusTest test: quick-perf-junit6 never starts a dedicated
// JVM, and fails the test before it runs. Each test method executes the select statements that its @ExpectSelect
// expects: only the check of the JVM annotation can fail it. QuickPerf recognizes an annotation by its class: the
// annotation libraries must be parent-first artifacts of quick-perf-sql-quarkus, otherwise QuickPerf ignores these
// annotations from Quarkus 3.22 on, and under continuous testing
@DisableQuickPerf
public class JvmAnnotationsTest {

    // Messages.jvmAnnotationsNotApplied of quick-perf-junit6
    private static final String HEAP_SIZE_NOT_APPLIED =
              "org.junit.jupiter.api.extension.ExtensionConfigurationException: [QUICK PERF] @HeapSize needs QuickPerf"
            + " to start a dedicated JVM for the test, but the QuickPerf JUnit 6 extension (quick-perf-junit6) executes"
            + " every test in the JVM running JUnit: it cannot apply it."
            + System.lineSeparator()
            + "Remove it. The QuickPerf extensions for JUnit 4, JUnit 5 and TestNG start a dedicated JVM for such a test.";

    private static final String EXPECT_NO_JVM_ISSUE_NOT_APPLIED =
              "org.junit.jupiter.api.extension.ExtensionConfigurationException: [QUICK PERF] @ExpectNoJvmIssue needs"
            + " QuickPerf to start a dedicated JVM for the test, but the QuickPerf JUnit 6 extension (quick-perf-junit6)"
            + " executes every test in the JVM running JUnit: it cannot apply it."
            + System.lineSeparator()
            + "Remove it. The QuickPerf extensions for JUnit 4, JUnit 5 and TestNG start a dedicated JVM for such a test.";

    // A file per executed test method of the scenarios, in the working directory of Maven: a JVM started for a test
    // would have the same one. A static field or a system property would not reveal an execution there.
    private static final Path EXECUTED_TEST_METHODS = Paths.get("target", "executed-test-methods");

    static void recordExecutionOf(String testMethod) {
        try {
            Files.createDirectories(EXECUTED_TEST_METHODS);
            Files.write(executionRecordOf(testMethod), new byte[0]);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static boolean isExecuted(String testMethod) {
        return Files.exists(executionRecordOf(testMethod));
    }

    private static Path executionRecordOf(String testMethod) {
        return EXECUTED_TEST_METHODS.resolve(JvmAnnotationsTest.class.getName() + "." + testMethod);
    }

    // The records of a build without clean
    @BeforeAll
    static void delete_the_execution_records() throws IOException {
        try (DirectoryStream<Path> records = Files.newDirectoryStream(EXECUTED_TEST_METHODS
                                                                    , JvmAnnotationsTest.class.getName() + ".*")) {
            for (Path record : records) {
                Files.delete(record);
            }
        } catch (NoSuchFileException noRecord) {
            // Nothing to delete
        }
    }

    @QuarkusTest
    public static class JvmAnnotationsOnAQuarkusTest {

        @Inject
        PlayerService playerService;

        @HeapSize(value = 50, unit = AllocationUnit.MEGA_BYTE)
        @ExpectSelect(2)
        @Test
        public void heap_size_executing_two_selects_expecting_two() {
            recordExecutionOf("heap_size_executing_two_selects_expecting_two");
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectNoJvmIssue
        @ExpectSelect(2)
        @Test
        public void expect_no_jvm_issue_executing_two_selects_expecting_two() {
            recordExecutionOf("expect_no_jvm_issue_executing_two_selects_expecting_two");
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        @ExpectSelect(2)
        @Test
        public void execute_two_selects_expecting_two() {
            recordExecutionOf("execute_two_selects_expecting_two");
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

    }

    @Test
    public void should_fail_a_quarkus_test_with_heap_size_before_it_runs() {
        ScenarioResult result = QuarkusScenarios.run(JvmAnnotationsOnAQuarkusTest.class);
        assertThat(result.getFailureOf("heap_size_executing_two_selects_expecting_two"))
                .contains(HEAP_SIZE_NOT_APPLIED)
                .doesNotContain("[PERF]")
                .doesNotContain("Suppressed");
        assertThat(isExecuted("heap_size_executing_two_selects_expecting_two")).as("Executed test method").isFalse();
    }

    @Test
    public void should_fail_a_quarkus_test_with_expect_no_jvm_issue_before_it_runs() {
        ScenarioResult result = QuarkusScenarios.run(JvmAnnotationsOnAQuarkusTest.class);
        assertThat(result.getFailureOf("expect_no_jvm_issue_executing_two_selects_expecting_two"))
                .contains(EXPECT_NO_JVM_ISSUE_NOT_APPLIED)
                .doesNotContain("[PERF]")
                .doesNotContain("Suppressed");
        assertThat(isExecuted("expect_no_jvm_issue_executing_two_selects_expecting_two")).as("Executed test method")
                                                                                          .isFalse();
    }

    @Test
    public void should_execute_the_other_tests_of_the_class() {
        ScenarioResult result = QuarkusScenarios.run(JvmAnnotationsOnAQuarkusTest.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(2);
        assertThat(result.isSuccessful("execute_two_selects_expecting_two")).as(result.toString()).isTrue();
        // The execution records of the other tests can be trusted
        assertThat(isExecuted("execute_two_selects_expecting_two")).as("Executed test method").isTrue();
    }

    // QuarkusTestExtension pushes a context of the mocks in its beforeEach callback and pops one in its afterEach
    // callback. quick-perf-junit6, registered before it by the autodetection of the extensions, fails the test with
    // @HeapSize after every beforeEach callback: the context of the test class, holding the mock installed in @BeforeAll,
    // stays for the next test. The test methods are ordered, and none depends on another one.
    @QuarkusTest
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    public static class JvmAnnotationOnAQuarkusTestUsingAMockOfTheClass {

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
        public void use_the_mock_before_the_test_with_heap_size() {
            assertThat(playerService.findPlayersWithTeamName()).containsExactly("Mocked player");
        }

        @Order(2)
        @HeapSize(value = 50, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void heap_size() {
            recordExecutionOf("heap_size");
        }

        @Order(3)
        @Test
        public void use_the_mock_after_the_test_with_heap_size() {
            assertThat(playerService.findPlayersWithTeamName()).containsExactly("Mocked player");
        }

    }

    @Test
    public void should_keep_the_mock_of_the_test_class_after_failing_a_quarkus_test_with_heap_size() {
        ScenarioResult result = QuarkusScenarios.run(JvmAnnotationOnAQuarkusTestUsingAMockOfTheClass.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("heap_size")).contains(HEAP_SIZE_NOT_APPLIED);
        assertThat(isExecuted("heap_size")).as("Executed test method").isFalse();
        assertThat(result.isSuccessful("use_the_mock_before_the_test_with_heap_size")).as(result.toString()).isTrue();
        assertThat(result.isSuccessful("use_the_mock_after_the_test_with_heap_size")).as(result.toString()).isTrue();
    }

    // An assumption of a @BeforeEach method, on the availability of a service for example. After an abort in a
    // @BeforeEach method, JUnit calls no beforeTestExecution callback: quick-perf-junit6 fails the test in its
    // afterEach callback. Otherwise the test would be reported as skipped, and @HeapSize would go unreported wherever
    // the assumption fails.
    @QuarkusTest
    public static class JvmAnnotationOnAQuarkusTestWithABeforeEachMethodAborting {

        @BeforeEach
        void abort_the_test() {
            assumeTrue(false, "a @BeforeEach method aborting the test");
        }

        @HeapSize(value = 50, unit = AllocationUnit.MEGA_BYTE)
        @Test
        public void heap_size() {
            recordExecutionOf("heap_size_with_a_before_each_method_aborting");
        }

    }

    @Test
    public void should_fail_a_quarkus_test_with_heap_size_whose_before_each_method_aborts() {
        ScenarioResult result = QuarkusScenarios.run(JvmAnnotationOnAQuarkusTestWithABeforeEachMethodAborting.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(1);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("heap_size"))
                .contains(HEAP_SIZE_NOT_APPLIED)
                .contains("Suppressed: org.opentest4j.TestAbortedException: Assumption failed: a @BeforeEach method"
                        + " aborting the test");
        assertThat(isExecuted("heap_size_with_a_before_each_method_aborting")).as("Executed test method").isFalse();
    }

}
