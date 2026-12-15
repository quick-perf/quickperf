/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng;

import org.quickperf.TestExecutionContext;
import org.quickperf.config.library.QuickPerfConfigs;
import org.quickperf.config.library.QuickPerfConfigsLoader;
import org.quickperf.config.library.SetOfAnnotationConfigs;
import org.quickperf.issue.JvmOrTestIssue;
import org.quickperf.issue.PerfIssuesEvaluator;
import org.quickperf.issue.PerfIssuesToFormat;
import org.quickperf.issue.TestIssue;
import org.quickperf.perfrecording.PerformanceRecording;
import org.quickperf.perfrecording.TestThreads;
import org.quickperf.reporter.QuickPerfReporter;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;

import java.lang.reflect.Method;
import java.util.Collection;

/**
 * TestNG listener executing the QuickPerf SQL annotations and core annotations, for example in the test classes
 * extending the {@code AbstractTestNGSpringContextTests} of Spring, in which {@code QuickPerfTestNGListener} of
 * {@code quick-perf-testng} executes no QuickPerf annotation. It executes the tests in the JVM running TestNG, and
 * never in a dedicated JVM: it does not support the JVM annotations.
 * <p>
 * Declare it with {@code @Listeners(QuickPerfSqlTestNGListener.class)} on each test class using QuickPerf annotations,
 * or on a superclass they share. To register it for every TestNG run instead, add a
 * {@code META-INF/services/org.testng.ITestNGListener} file containing
 * {@code org.quickperf.testng.QuickPerfSqlTestNGListener}. The SQL annotations also need
 * {@code quick-perf-sql-annotations} and a {@code DataSource} proxied by QuickPerf: the QuickPerf Spring Boot SQL
 * starters bring both.
 * <p>
 * It also checks each configuration method, such as a {@code @BeforeMethod} method, against the annotations of the
 * class declaring it and the global annotations. Do not execute the tests in parallel: the listener keeps the state of
 * one test at a time.
 */
public class QuickPerfSqlTestNGListener implements IInvokedMethodListener {

    private final QuickPerfConfigs quickPerfConfigs = QuickPerfConfigsLoader.INSTANCE.loadQuickPerfConfigs();

    private final PerfIssuesEvaluator perfIssuesEvaluator = PerfIssuesEvaluator.INSTANCE;

    private final PerformanceRecording performanceRecording = PerformanceRecording.INSTANCE;

    private final QuickPerfReporter quickPerfReporter = QuickPerfReporter.INSTANCE;

    private TestExecutionContext testExecutionContext;

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        // Claim the thread invoking the method, configuration methods
        // included, even if QuickPerf is disabled for the test: without that,
        // its SQL would be recorded for the tests recording at the same time.
        TestThreads.markCurrentThread();
        TestExecutionContext testExecutionContext = buildTestExecutionContextFrom(method);
        this.testExecutionContext = testExecutionContext;
        if (!this.testExecutionContext.isQuickPerfDisabled()) {
            performanceRecording.start(this.testExecutionContext);
        }
    }

    private TestExecutionContext buildTestExecutionContextFrom(IInvokedMethod method) {
        ITestNGMethod testNGMethod = method.getTestMethod();
        Method testMethod = testNGMethod.getConstructorOrMethod().getMethod();
        int noAllocationOffsetBecauseOnlyOneJvm = 0;
        return TestExecutionContext.buildFrom(quickPerfConfigs, testMethod, noAllocationOffsetBecauseOnlyOneJvm);
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        if (this.testExecutionContext.isQuickPerfDisabled()) {
            return;
        }
        quickPerfProcessingAfterMethodExecution(testResult);
    }

    private void quickPerfProcessingAfterMethodExecution(ITestResult testResult) {

        performanceRecording.stop(testExecutionContext);

        SetOfAnnotationConfigs testAnnotationConfigs = quickPerfConfigs.getTestAnnotationConfigs();

        JvmOrTestIssue jvmOrTestIssue = buildTestIssueFrom(testResult);

        Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat =
                perfIssuesEvaluator.evaluatePerfIssuesIfNoJvmIssue( testAnnotationConfigs
                                                                  , testExecutionContext
                                                                  , jvmOrTestIssue);

        testExecutionContext.cleanResources();

        reportIssues(testResult, jvmOrTestIssue, groupOfPerfIssuesToFormat);

    }

    private JvmOrTestIssue buildTestIssueFrom(ITestResult testResult) {
        Throwable throwable = testResult.getThrowable();
        TestIssue testIssue = TestIssue.buildFrom(throwable);
        return JvmOrTestIssue.buildFrom(testIssue);
    }

    private void reportIssues(ITestResult testResult, JvmOrTestIssue jvmOrTestIssue, Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat) {
        try {
            quickPerfReporter.report(jvmOrTestIssue, groupOfPerfIssuesToFormat, testExecutionContext);
        } catch (Throwable throwable) {
            testResult.setThrowable(throwable);
            testResult.setStatus(ITestResult.FAILURE);
        }
    }

}


