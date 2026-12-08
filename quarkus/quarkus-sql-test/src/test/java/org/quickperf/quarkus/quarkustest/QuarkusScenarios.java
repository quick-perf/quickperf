/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest;

import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.TestSource;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/**
 * Executes a scenario, a test class annotated with <code>@QuarkusTest</code> or <code>@QuarkusIntegrationTest</code>,
 * with a nested JUnit launcher, and returns the result of each of its tests.
 * <p>
 * The class is selected by name, in a new launcher session. From Quarkus 3.22 on, Quarkus loads a
 * <code>@QuarkusTest</code> class with its own class loader only when JUnit loads the class by its name: a
 * <code>Class</code> object loaded by the class loader of the outer test makes the scenario fail with "should have
 * been loaded with a QuarkusClassLoader".
 * <p>
 * The outer test must disable QuickPerf (<code>@DisableQuickPerf</code>): the QuickPerf JUnit extension, registered
 * by the autodetection of the JUnit extensions that Quarkus enables, would otherwise also record the SQL statements
 * of the scenario.
 * <p>
 * The result of each test of the scenarios is also written to target/quarkus-scenarios.txt, or to the file given by the
 * system property quarkus-scenarios.result-file. The script continuous-testing.sh checks that the tests of
 * target/quarkus-scenarios.txt fail under continuous testing (mvn quarkus:test), where Quarkus executes the
 * scenarios itself. Continuous testing never executes the <code>@QuarkusIntegrationTest</code> classes: Failsafe,
 * which executes the outer tests of these scenarios (*IT), sets quarkus-scenarios.result-file to
 * target/quarkus-integration-test-scenarios.txt. A test method of a <code>@Nested</code> class is named after this
 * class, as continuous testing does. Each invocation of a test template (<code>@ParameterizedTest</code>,
 * <code>@RepeatedTest</code>) is a test. For continuous testing, a test template of a scenario:
 * <ul>
 * <li>names its invocations with a display name starting with the display name of its method
 * (<code>{displayName}</code>): before Quarkus 4, continuous testing names an invocation
 * <code>&lt;simple class name&gt;#&lt;display name of the invocation&gt;</code>, without the method name otherwise;</li>
 * <li>has at most one failing invocation: continuous testing reports a failed invocation in place of its test
 * template, so it counts one failed invocation per test template.</li>
 * </ul>
 * <p>
 * A scenario can also be executed with JUnit configuration parameters, for example to disable the autodetection of
 * the JUnit extensions: they take precedence over the junit-platform.properties file of Quarkus, whose other
 * parameters still apply. Continuous testing cannot apply them to a class: such a scenario is a top-level class, which
 * continuous-testing.sh does not select, with a name that neither Surefire nor Failsafe selects, and its results are
 * written to another file than target/quarkus-scenarios.txt.
 */
public final class QuarkusScenarios {

    // A scenario starts a Quarkus application: run each scenario class once per configuration parameters and result
    // file, even if several outer tests check it
    private static final Map<String, ScenarioResult> RESULTS = new LinkedHashMap<>();

    // The result files already written by this JVM: the first write replaces the results of a previous execution
    private static final Set<Path> WRITTEN_RESULT_FILES = new HashSet<>();

    // Continuous testing does not execute the @QuarkusIntegrationTest scenarios: the configuration of Failsafe, which
    // executes them, gives another file
    private static final Path RESULT_FILE = Paths.get(System.getProperty("quarkus-scenarios.result-file"
                                                                         , "target/quarkus-scenarios.txt"));

    private QuarkusScenarios() { }

    public static ScenarioResult run(Class<?> scenarioClass) {
        return run(scenarioClass, Collections.emptyMap(), RESULT_FILE);
    }

    /**
     * @param configurationParameters JUnit configuration parameters, for example
     *                                <code>junit.jupiter.extensions.autodetection.enabled=false</code>
     * @param resultFile              the file receiving the result of each test of the scenario: not
     *                                target/quarkus-scenarios.txt, whose tests continuous-testing.sh executes without
     *                                these parameters
     */
    public static synchronized ScenarioResult run(Class<?> scenarioClass
                                                , Map<String, String> configurationParameters
                                                , Path resultFile) {
        String scenarioClassName = scenarioClass.getName();
        String key = scenarioClassName + ' ' + new TreeMap<>(configurationParameters) + ' ' + resultFile;
        ScenarioResult result = RESULTS.get(key);
        if (result == null) {
            result = execute(scenarioClassName, configurationParameters);
            write(result, resultFile);
            RESULTS.put(key, result);
        }
        return result;
    }

    // One line per test, with the name continuous testing gives to its method: <simple class name>#<method>() <status>
    private static void write(ScenarioResult result, Path resultFile) {
        StringBuilder lines = new StringBuilder();
        for (TestRun testRun : result.testRuns) {
            lines.append(testRun.simpleClassName).append('#').append(testRun.methodName).append("() ")
                 .append(testRun.result.getStatus()).append(System.lineSeparator());
        }
        try {
            Path absoluteResultFile = resultFile.toAbsolutePath().normalize();
            Files.createDirectories(absoluteResultFile.getParent());
            if (WRITTEN_RESULT_FILES.add(absoluteResultFile)) {
                Files.deleteIfExists(absoluteResultFile);
            }
            Files.write(absoluteResultFile, lines.toString().getBytes(StandardCharsets.UTF_8)
                      , StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static ScenarioResult execute(String scenarioClassName, Map<String, String> configurationParameters) {
        ResultListener resultListener = new ResultListener();
        // A configuration parameter of the request takes precedence over the junit-platform.properties file
        LauncherDiscoveryRequest request =
                LauncherDiscoveryRequestBuilder.request()
                                               .selectors(selectClass(scenarioClassName))
                                               .configurationParameters(configurationParameters)
                                               .build();
        try (LauncherSession session = LauncherFactory.openSession()) {
            session.getLauncher().execute(request, resultListener);
        }
        return new ScenarioResult(scenarioClassName, configurationParameters, resultListener.testRuns
                                , resultListener.containerFailures);
    }

    // A test: a test method, or an invocation of a test template
    private static class TestRun {

        private final String simpleClassName;

        private final String methodName;

        private final String displayName;

        private final TestExecutionResult result;

        private TestRun(TestIdentifier testIdentifier, TestExecutionResult result) {
            TestSource testSource = testIdentifier.getSource().orElse(null);
            if (testSource instanceof MethodSource) {
                MethodSource methodSource = (MethodSource) testSource;
                this.simpleClassName = simpleNameOf(methodSource.getClassName());
                this.methodName = methodSource.getMethodName();
            } else {
                this.simpleClassName = "";
                this.methodName = testIdentifier.getDisplayName();
            }
            this.displayName = testIdentifier.getDisplayName();
            this.result = result;
        }

        // As continuous testing: Outer$Scenario$Nested gives Nested
        private static String simpleNameOf(String className) {
            int separatorIndex = Math.max(className.lastIndexOf('.'), className.lastIndexOf('$'));
            return className.substring(separatorIndex + 1);
        }

        private boolean isFailed() {
            return result.getStatus() == TestExecutionResult.Status.FAILED;
        }

    }

    private static class ResultListener implements TestExecutionListener {

        private final List<TestRun> testRuns = Collections.synchronizedList(new ArrayList<>());

        private final List<Throwable> containerFailures = Collections.synchronizedList(new ArrayList<>());

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                testRuns.add(new TestRun(testIdentifier, testExecutionResult));
            } else if (testExecutionResult.getStatus() != TestExecutionResult.Status.SUCCESSFUL) {
                testExecutionResult.getThrowable().ifPresent(containerFailures::add);
            }
        }

        @Override
        public void executionSkipped(TestIdentifier testIdentifier, String reason) {
            if (testIdentifier.isTest()) {
                testRuns.add(new TestRun(testIdentifier, TestExecutionResult.aborted(new IllegalStateException(
                        "Skipped: " + reason))));
            }
        }

    }

    public static class ScenarioResult {

        private final String scenarioClassName;

        private final Map<String, String> configurationParameters;

        private final List<TestRun> testRuns;

        private final List<Throwable> containerFailures;

        private ScenarioResult(String scenarioClassName
                             , Map<String, String> configurationParameters
                             , List<TestRun> testRuns
                             , List<Throwable> containerFailures) {
            this.scenarioClassName = scenarioClassName;
            this.configurationParameters = new TreeMap<>(configurationParameters);
            this.testRuns = testRuns;
            this.containerFailures = containerFailures;
        }

        /**
         * @return the number of tests, each invocation of a test template being a test
         */
        public int getNumberOfTests() {
            return testRuns.size();
        }

        public long getNumberOfFailures() {
            return testRuns.stream().filter(TestRun::isFailed).count();
        }

        /**
         * @return the number of tests of the test method: its number of invocations for a test template
         */
        public int getNumberOfTestsOf(String methodName) {
            return testRunsOf(methodName).size();
        }

        public long getNumberOfFailuresOf(String methodName) {
            return testRunsOf(methodName).stream().filter(TestRun::isFailed).count();
        }

        public boolean isSuccessful(String methodName) {
            return testRunOf(methodName).result.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
        }

        /**
         * @return the stack trace of the failure, with its causes
         */
        public String getFailureOf(String methodName) {
            return failureOf(testRunOf(methodName));
        }

        /**
         * @param displayName the display name of an invocation of the test template <code>methodName</code>
         */
        public boolean isSuccessful(String methodName, String displayName) {
            return testRunOf(methodName, displayName).result.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
        }

        /**
         * @param displayName the display name of an invocation of the test template <code>methodName</code>
         * @return the stack trace of the failure, with its causes
         */
        public String getFailureOf(String methodName, String displayName) {
            return failureOf(testRunOf(methodName, displayName));
        }

        private String failureOf(TestRun testRun) {
            TestExecutionResult result = testRun.result;
            if (result.getStatus() == TestExecutionResult.Status.SUCCESSFUL || !result.getThrowable().isPresent()) {
                throw new AssertionError(testRun.displayName + " did not fail. " + this);
            }
            return stackTraceOf(result.getThrowable().get());
        }

        private List<TestRun> testRunsOf(String methodName) {
            return testRuns.stream().filter(testRun -> testRun.methodName.equals(methodName))
                           .collect(Collectors.toList());
        }

        private TestRun testRunOf(String methodName) {
            List<TestRun> testRunsOfTheMethod = testRunsOf(methodName);
            if (testRunsOfTheMethod.isEmpty()) {
                throw new AssertionError("No result for the test method " + methodName + ". " + this);
            }
            if (testRunsOfTheMethod.size() > 1) {
                throw new AssertionError(testRunsOfTheMethod.size() + " results for the test method " + methodName
                                       + ", 1 expected: give the display name of a test template invocation. " + this);
            }
            return testRunsOfTheMethod.get(0);
        }

        private TestRun testRunOf(String methodName, String displayName) {
            return testRunsOf(methodName).stream().filter(testRun -> testRun.displayName.equals(displayName))
                                         .findFirst()
                                         .orElseThrow(() -> new AssertionError("No result for the test " + displayName
                                                                             + " of " + methodName + ". " + this));
        }

        private static String stackTraceOf(Throwable throwable) {
            StringWriter stringWriter = new StringWriter();
            throwable.printStackTrace(new PrintWriter(stringWriter));
            return stringWriter.toString();
        }

        @Override
        public String toString() {
            StringBuilder description = new StringBuilder("Results of " + scenarioClassName);
            if (!configurationParameters.isEmpty()) {
                description.append(" with the configuration parameters ").append(configurationParameters);
            }
            description.append(':');
            for (TestRun testRun : testRuns) {
                TestExecutionResult result = testRun.result;
                description.append(System.lineSeparator()).append("- ").append(testRun.simpleClassName).append('#')
                           .append(testRun.methodName);
                if (!testRun.displayName.equals(testRun.methodName + "()")) {
                    description.append(" [").append(testRun.displayName).append(']');
                }
                description.append(": ").append(result.getStatus());
                result.getThrowable().ifPresent(throwable -> description.append(System.lineSeparator())
                                                                        .append(stackTraceOf(throwable)));
            }
            for (Throwable containerFailure : containerFailures) {
                description.append(System.lineSeparator()).append("- class failure: ")
                           .append(System.lineSeparator()).append(stackTraceOf(containerFailure));
            }
            return description.toString();
        }

    }

}
