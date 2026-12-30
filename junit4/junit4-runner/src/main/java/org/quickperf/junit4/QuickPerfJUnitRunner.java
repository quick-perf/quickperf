/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit4;

import junit.runner.Version;
import org.junit.Test;
import org.junit.runner.notification.RunNotifier;
import org.junit.runners.BlockJUnit4ClassRunner;
import org.junit.runners.model.FrameworkMethod;
import org.junit.runners.model.InitializationError;
import org.junit.runners.model.Statement;
import org.quickperf.SystemProperties;
import org.quickperf.TestExecutionContext;
import org.quickperf.config.library.QuickPerfConfigs;
import org.quickperf.config.library.QuickPerfConfigsLoader;
import org.quickperf.jvm.JVM;
import org.quickperf.perfrecording.TestThreads;

import java.lang.reflect.Method;
import java.util.List;

/**
 * The QuickPerf runner for JUnit 4. It executes the QuickPerf annotations of the tests, such as the core annotations
 * and the JVM annotations. Register it on the test class with {@code @RunWith(QuickPerfJUnitRunner.class)}. With
 * Spring, use {@code QuickPerfSpringRunner} instead.
 * <p>
 * QuickPerf measures the test method only, without its {@code @Before} and {@code @After} methods. When the
 * annotations of a test need a dedicated JVM, such as {@code @HeapSize} or {@code @MeasureHeapAllocation}, the runner
 * executes the test method, with its {@code @Before} and {@code @After} methods, in a new JVM. The SQL annotations
 * need {@code quick-perf-sql-annotations} and a {@code DataSource} proxied by QuickPerf, built with
 * {@code QuickPerfSqlDataSourceBuilder}.
 */
public class QuickPerfJUnitRunner extends BlockJUnit4ClassRunner {

    private static final Statement NO_STATEMENT = new Statement() {
        @Override
        public void evaluate() {
        }
    };

    private final QuickPerfConfigs quickPerfConfigs = QuickPerfConfigsLoader.INSTANCE.loadQuickPerfConfigs();

    // JUnit calls methodInvoker, withBefores and withAfters one after the other, on the thread executing the test. When
    // the test methods of a class are executed in parallel, several threads call them on this runner at the same time:
    // with a context shared by the threads, a test could be evaluated with the annotations of another test.
    private final ThreadLocal<TestExecutionContext> testExecutionContextOfCurrentThread = new ThreadLocal<>();

    /**
     * Creates the runner of a test class. JUnit calls this constructor for a test class annotated with
     * {@code @RunWith(QuickPerfJUnitRunner.class)}.
     *
     * @param klass the test class
     * @throws InitializationError if the test class is malformed
     */
    public QuickPerfJUnitRunner(Class<?> klass) throws InitializationError {
        super(klass);
    }

    // Marks the thread executing the class-level code (class rules,
    // @BeforeClass and @AfterClass methods) as a test thread. With a parallel
    // computer, it may run no test method itself.
    @Override
    protected Statement classBlock(RunNotifier notifier) {
        return new TestThreadMarkingStatement(super.classBlock(notifier));
    }

    // Marks the thread as a test thread before JUnit creates the test
    // instance, even if QuickPerf is disabled for the test. Otherwise, the
    // SQL that the test executes on this thread before starting its own
    // recording, or all its SQL if QuickPerf is disabled, would be recorded
    // by the tests recording at the same time.
    @Override
    protected void runChild(FrameworkMethod method, RunNotifier notifier) {
        TestThreads.markCurrentThread();
        super.runChild(method, notifier);
    }

    @Override
    protected void validateTestMethods(List<Throwable> errors) {
        validatePublicVoidNoArgMethods(Test.class, false, errors);
    }

    @Override
    public List<FrameworkMethod> computeTestMethods() {
        return getTestClass().getAnnotatedMethods(Test.class);
    }

    // Under @Test(timeout = ...), JUnit executes the returned statement on a
    // thread started for the test method: the statement marks it as a test
    // thread before the test method executes, even if QuickPerf is disabled.
    @Override
    public Statement methodInvoker(FrameworkMethod frameworkMethod, Object test) {
        Method testMethod = frameworkMethod.getMethod();

        int runnerAllocationOffset = findJUnit4AllocationOffset();

        TestExecutionContext testExecutionContext = TestExecutionContext.buildFrom(quickPerfConfigs
                                                                                 , testMethod
                                                                                 , runnerAllocationOffset);
        testExecutionContextOfCurrentThread.set(testExecutionContext);

        if(testExecutionContext.isQuickPerfDisabled()) {
            return new TestThreadMarkingStatement(super.methodInvoker(frameworkMethod, test));
        }

        if  (       SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()
                || testExecutionContext.testExecutionUsesOneJVM()
            ) {
            QuickPerfMethod quickPerfMethod = new QuickPerfMethod( testMethod
                                                                 , testExecutionContext);
            return new TestThreadMarkingStatement(super.methodInvoker(quickPerfMethod, test));
        }

        return NO_STATEMENT;
    }

    private int findJUnit4AllocationOffset() {
        int allocationOffsetBeforeJava16 = findAllocationOffsetBeforeJava16();
        JVM.Version jvmVersion = JVM.INSTANCE.version;
        if(jvmVersion.isLessThanTo16()) {
            return allocationOffsetBeforeJava16;
        }
        return allocationOffsetBeforeJava16 + 8;
    }

    private int findAllocationOffsetBeforeJava16() {
        JVM.Version jvmVersion = JVM.INSTANCE.version;
        if (jvmVersion.isGreaterThanOrEqualTo12() && !junit4_13IsUsed()) {
            return 72;
        }
        return 40;
    }

    private boolean junit4_13IsUsed() {
        String junit4Version = Version.id();
        return junit4Version.startsWith("4.13");
    }

    @Override
    public Statement withBefores(FrameworkMethod frameworkMethod, Object testInstance, Statement statement) {

        TestExecutionContext testExecutionContext = testExecutionContextOfCurrentThread.get();

        if (       SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()
                || testExecutionContext.testExecutionUsesOneJVM()
                || testExecutionContext.isQuickPerfDisabled()
           ) {
            return super.withBefores(frameworkMethod, testInstance, statement);
        }

        return NO_STATEMENT;

    }

    @Override
    public Statement withAfters(FrameworkMethod frameworkMethod, Object testInstance, Statement statement) {
        Statement junitAfters = super.withAfters(frameworkMethod, testInstance, statement);
        TestExecutionContext testExecutionContext = testExecutionContextOfCurrentThread.get();
        testExecutionContextOfCurrentThread.remove();
        if(SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()) {
            return new TestMethodCompletionResettingStatement(junitAfters);
        }
        if(testExecutionContext.isQuickPerfDisabled()) {
            // Under a Timeout rule, JUnit executes the @Before methods, the
            // test method and the @After methods on a thread started for the
            // test. MainJvmAfterJUnitStatement marks it if QuickPerf is enabled.
            return new TestThreadMarkingStatement(junitAfters);
        }
        return new MainJvmAfterJUnitStatement(  frameworkMethod
                                              , getTestClass().getJavaClass()
                                              , testExecutionContext
                                              , quickPerfConfigs
                                              , junitAfters);
    }

}
