/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5;

import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.DynamicTestInvocationContext;
import org.junit.jupiter.api.extension.ExtensionConfigurationException;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.junit.platform.commons.support.AnnotationSupport;
import org.quickperf.SystemProperties;
import org.quickperf.TestExecutionContext;
import org.quickperf.config.library.QuickPerfConfigs;
import org.quickperf.config.library.QuickPerfConfigsLoader;
import org.quickperf.config.library.SetOfAnnotationConfigs;
import org.quickperf.issue.JvmError;
import org.quickperf.issue.JvmIssue;
import org.quickperf.issue.TestIssue;
import org.quickperf.issue.JvmOrTestIssue;
import org.quickperf.issue.PerfIssuesEvaluator;
import org.quickperf.issue.PerfIssuesToFormat;
import org.quickperf.jvm.JVM;
import org.quickperf.perfrecording.PerformanceRecording;
import org.quickperf.perfrecording.TestThreads;
import org.quickperf.reporter.QuickPerfReporter;
import org.quickperf.testlauncher.NewJvmTestLauncher;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;

/**
 * The QuickPerf extension for JUnit 5. It executes the QuickPerf annotations of the tests, such as the core annotations
 * and the JVM annotations. QuickPerf measures the test method only, without its {@code @BeforeEach} and
 * {@code @AfterEach} methods. When the annotations of a test need a dedicated JVM, such as {@code @HeapSize} or
 * {@code @MeasureHeapAllocation}, the extension executes the test method in a new JVM. The SQL annotations need
 * {@code quick-perf-sql-annotations} and a {@code DataSource} proxied by QuickPerf.
 * <p>
 * Register it with {@link QuickPerfTest} on the test class. You can also register it for every test class by enabling
 * the automatic registration of extensions, with {@code junit.jupiter.extensions.autodetection.enabled=true} in a
 * {@code junit-platform.properties} file: {@code quick-perf-junit5} declares this extension in
 * {@code META-INF/services/org.junit.jupiter.api.extension.Extension}. It needs JUnit 5.6 or later, and also runs on
 * JUnit 6.
 */
public class QuickPerfTestExtension implements BeforeAllCallback, BeforeEachCallback, BeforeTestExecutionCallback
                                             , AfterEachCallback, InvocationInterceptor {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(QuickPerfTestExtension.class);

    // Shared with the QuickPerf JUnit 6 extension (quick-perf-junit6), which fails a test that both extensions would
    // record: their SQL recorders would displace each other
    private static final ExtensionContext.Namespace QUICK_PERF_EXTENSIONS =
            ExtensionContext.Namespace.create("org.quickperf.junit");

    // A dynamic test is not invoked by reflection: there is no allocation to subtract
    private static final int DYNAMIC_TEST_ALLOCATION_OFFSET = 0;

    // In the store of the extension context of the test method or of the test template invocation, never of a class
    // context: Store.get also searches the parent contexts
    private static final String TEST_METHOD_INTERCEPTED = "testMethodIntercepted";

    // The exception failing a test that this extension cannot prepare, because of an invalid annotation value for example,
    // caught in beforeEach, and removed and thrown in beforeTestExecution, or in afterEach when JUnit does not call
    // beforeTestExecution: a RuntimeException, or a LinkageError, such as the ExceptionInInitializerError of a class of
    // QuickPerf whose initialization calls a user class failing, the class specifying the global annotations for example.
    // In the store of the extension context of the test method or of the test template invocation, as
    // TEST_METHOD_INTERCEPTED.
    private static final String TEST_FAILURE = "testFailure";

    private static final String NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE =
              "[QUICK PERF] The QuickPerf JUnit 5 extension (quick-perf-junit5) did not execute the test method, so it"
            + " checked no performance property: an extension registered before it executed or skipped the test"
            + " method itself."
            + System.lineSeparator()
            + "Register QuickPerf first: declare @QuickPerfTest before the other extension annotations, or enable the"
            + " autodetection of extensions.";

    private final QuickPerfConfigs quickPerfConfigs =  QuickPerfConfigsLoader.INSTANCE.loadQuickPerfConfigs();

    private final PerformanceRecording performanceRecording = PerformanceRecording.INSTANCE;

    private final PerfIssuesEvaluator perfIssuesEvaluator = PerfIssuesEvaluator.INSTANCE;

    private final QuickPerfReporter quickPerfReporter = QuickPerfReporter.INSTANCE;

    // The callbacks and interceptors of this extension mark the threads executing the code of the test class as test
    // threads, even if QuickPerf is disabled for the test: without that, the SQL of this code would be recorded for the
    // tests recording at the same time. JUnit may execute this code on several threads: with concurrent execution, the
    // class and each of its tests can be executed by different threads; with @Timeout(threadMode = SEPARATE_THREAD),
    // each lifecycle method and test method is executed on a thread started for it.

    // JUnit creates the test instance before calling beforeAll with @TestInstance(PER_CLASS), and before calling
    // beforeEach otherwise. SpringExtension loads its ApplicationContext when it post-processes the test instance, after
    // this interceptor: Hibernate or Flyway may execute SQL when the context starts.
    @Override
    public <T> T interceptTestClassConstructor(Invocation<T> invocation, ReflectiveInvocationContext<Constructor<T>> invocationContext, ExtensionContext extensionContext) throws Throwable {
        TestThreads.markCurrentThread();
        return invocation.proceed();
    }

    // Before the beforeAll callbacks of the extensions registered after this one, and the @BeforeAll methods
    @Override
    public void beforeAll(ExtensionContext extensionContext) {
        TestThreads.markCurrentThread();
        markRegistrationIn(extensionContext);
    }

    // Also in beforeEach, for an extension registered on the test method only
    private static void markRegistrationIn(ExtensionContext extensionContext) {
        extensionContext.getStore(QUICK_PERF_EXTENSIONS).put(QuickPerfTestExtension.class.getName(), Boolean.TRUE);
    }

    @Override
    public void interceptBeforeAllMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext) throws Throwable {
        TestThreads.markCurrentThread();
        invocation.proceed();
    }

    @Override
    public void interceptAfterAllMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext) throws Throwable {
        TestThreads.markCurrentThread();
        invocation.proceed();
    }

    @Override
    public void beforeEach(ExtensionContext extensionContext) {
        // Before the beforeEach callbacks of the extensions registered after this one, and the @BeforeEach methods
        TestThreads.markCurrentThread();
        markRegistrationIn(extensionContext);
        // A test that cannot be prepared fails in beforeTestExecution, see there. Without a TestExecutionContext, its
        // @BeforeEach and @AfterEach methods are executed in this JVM, and afterEach checks nothing.
        try {
            prepareTestExecutionContext(extensionContext);
        } catch (RuntimeException | LinkageError testFailure) {
            extensionContext.getStore(NAMESPACE).put(TEST_FAILURE, testFailure);
        }
    }

    private void prepareTestExecutionContext(ExtensionContext extensionContext) {
        Method testMethod = extensionContext.getRequiredTestMethod();
        if (isTestFactory(testMethod)) {
            // A test factory has no TestExecutionContext: each of its dynamic tests has its own, see
            // executeDynamicTestAndRecordPerformance. QuickPerf measures neither the test factory method nor its
            // @BeforeEach and @AfterEach methods.
            return;
        }
        int junit5AllocationOffset = findJunit5AllocationOffset();
        TestExecutionContext testExecutionContext = TestExecutionContext.buildFrom(quickPerfConfigs
                                                            , testMethod
                                                            , junit5AllocationOffset);
        extensionContext.getStore(NAMESPACE).put(TestExecutionContext.class, testExecutionContext);
    }

    // After every beforeEach callback and @BeforeEach method, and before the interceptors of the test method. A test that
    // cannot be prepared, because of an invalid annotation value for example, fails here and not in beforeEach: JUnit
    // would then skip the beforeEach callbacks of the extensions registered after this one, but still call their
    // afterEach callbacks. Such an extension would release in afterEach what it never set up in beforeEach.
    // Not in an interceptor either: an extension registered before this one can execute the test method itself, and a
    // TestExecutionExceptionHandler could report the test as successful.
    @Override
    public void beforeTestExecution(ExtensionContext extensionContext) {
        throwTestFailureIfAny(extensionContext);
    }

    // Removed before being thrown: with this extension registered twice, the test fails once
    private static void throwTestFailureIfAny(ExtensionContext extensionContext) {
        Throwable testFailure = extensionContext.getStore(NAMESPACE).remove(TEST_FAILURE, Throwable.class);
        if (testFailure instanceof Error) {
            throw (Error) testFailure;
        }
        if (testFailure != null) {
            throw (RuntimeException) testFailure;
        }
    }

    // As JUnit, which executes a method returning void, and annotated with @TestFactory and @Test, as a test method
    private static boolean isTestFactory(Method testMethod) {
        return     AnnotationSupport.isAnnotated(testMethod, TestFactory.class)
                && !testMethod.getReturnType().equals(void.class);
    }

    private TestExecutionContext getTestExecutionContext(ExtensionContext extensionContext) {
        return extensionContext.getStore(NAMESPACE).get(TestExecutionContext.class, TestExecutionContext.class);
    }

    // On the thread that executed beforeEach and built the context. JUnit calls afterEach even when the test method was
    // not executed, after a failure or an abort in a @BeforeEach method for example, or was executed on another thread,
    // with @Timeout(threadMode = SEPARATE_THREAD) for example. Releases the recorders that registered themselves when
    // the context was built (@DisplaySql, @ProfileConnection): they would otherwise display the SQL of the next tests
    // executed by this thread. The resources can be released twice.
    @Override
    public void afterEach(ExtensionContext extensionContext) {
        // The exception failing a test that this extension cannot prepare is still there if JUnit did not call
        // beforeTestExecution: a @BeforeEach method, a beforeEach callback, or a beforeTestExecution callback called
        // before this one failed or aborted. The test still fails with it. After an abort, which would report the test
        // as skipped, JUnit reports this exception, with the abort as a suppressed exception. After a failure, JUnit
        // reports the failure, with this exception as a suppressed exception.
        throwTestFailureIfAny(extensionContext);
        TestExecutionContext testExecutionContext = getTestExecutionContext(extensionContext);
        if (testExecutionContext == null) {
            // A test factory, whose dynamic tests QuickPerf checks when it intercepts them, or a test failed by the
            // building of its context
            return;
        }
        testExecutionContext.cleanResources();
        // A test with no annotation applied has no performance property that could go unchecked
        boolean notExecutedThroughQuickPerf =    !isTestMethodIntercepted(extensionContext)
                                              && !testExecutionContext.isQuickPerfDisabled()
                                              && testExecutionContext.getPerfAnnotations().length > 0
                                              && !extensionContext.getExecutionException().isPresent();
        if (notExecutedThroughQuickPerf) {
            // An extension registered before this one executed or skipped the test method without proceeding with the
            // invocation: the test would pass with no performance property checked
            throw new ExtensionConfigurationException(NOT_EXECUTED_THROUGH_QUICKPERF_MESSAGE);
        }
    }

    // Called first by the interceptors of the test method and of the test template invocations: a test that QuickPerf
    // executes in a JVM started for it is executed through QuickPerf too, although this JVM skips the invocation.
    private static void markTestMethodIntercepted(ExtensionContext extensionContext) {
        extensionContext.getStore(NAMESPACE).put(TEST_METHOD_INTERCEPTED, Boolean.TRUE);
    }

    private static boolean isTestMethodIntercepted(ExtensionContext extensionContext) {
        return extensionContext.getStore(NAMESPACE).get(TEST_METHOD_INTERCEPTED) != null;
    }

    private int findJunit5AllocationOffset() {
        JVM.Version jvmVersion = JVM.INSTANCE.version;
        if(jvmVersion.isGreaterThanOrEqualTo16()) {
            return  48;
        }
        return 40;
    }

    // we need to skip BeforeEach/AfterEach if we plan to fork as they will be executed in the forked VM, except for a test factory, see testWillFork
    // FIXME we should also do this for BeforeAll/AfterAll but the TestExecutionContext is not yet created so we don't know at this stage that we need to fork.
    @Override
    public void interceptBeforeEachMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext) throws Throwable {
        TestThreads.markCurrentThread();
        if(invocationContext.getTargetClass().equals(QuickPerfTestExtension.class)){
            // We proceed with our own BeforeEach as we need it for all cases.
            // Note that currently this never happens as our BeforeEach is not intercepted by our own extension,
            // maybe it's a bug in JUnit or maybe not but we keep this as a safeguard.
            invocation.proceed();
        }
        else if (testWillFork(extensionContext)) {
            // we skip the BeforeEach if the test will fork
            invocation.skip();
        }
        else {
            invocation.proceed();
        }
    }

    @Override
    public void interceptAfterEachMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext) throws Throwable {
        TestThreads.markCurrentThread();
        if (testWillFork(extensionContext)) {
            // we skip the AfterEach if the test will fork
            invocation.skip();
        }
        else {
            invocation.proceed();
        }
    }

    // A test factory method has no TestExecutionContext. It is executed in the test JVM, and again in the JVM of each of
    // its dynamic tests needing a specific JVM: its BeforeEach/AfterEach are executed in every JVM, so that it provides
    // the same dynamic tests in every JVM.
    private boolean testWillFork(ExtensionContext extensionContext) {
        TestExecutionContext testExecutionContext = getTestExecutionContext(extensionContext);
        return     testExecutionContext != null
                && testExecutionContext.testExecutionUsesTwoJVMs()
                && !SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate();
    }

    @Override
    public <T> T interceptTestFactoryMethod(Invocation<T> invocation, ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext) throws Throwable {
        TestThreads.markCurrentThread();
        return invocation.proceed();
    }

    @Override
    public void interceptTestTemplateMethod(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext, ExtensionContext extensionContext) throws Throwable {
        // Be careful that this method will be called by each invocation of the test template defines by a single test template method.
        // Normal lifecycle will apply.
        TestThreads.markCurrentThread();
        if (isTestMethodIntercepted(extensionContext)) {
            // Another instance measures the test, see isAlreadyInterceptedByAnotherInstance
            invocation.proceed();
            return;
        }
        markTestMethodIntercepted(extensionContext);
        TestExecutionContext testExecutionContext = getTestExecutionContext(extensionContext);

        if (testExecutionContext.isQuickPerfDisabled()) {
            invocation.proceed();
            return;
        }

        if(SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()) {
            executeTestMethodInNewJvmAndRecordPerformance(invocation, invocationContext, testExecutionContext);
            return;
        }

        TestToExecuteInNewJvm testToExecuteInNewJvm = TestToExecuteInNewJvm.buildFrom(extensionContext);
        JvmOrTestIssue jvmOrTestIssue = executeTestMethodAndRecordPerformance(invocation, invocationContext.getTargetClass(), invocationContext.getExecutable(), testExecutionContext, testToExecuteInNewJvm);
        processJvmOrTestIssue(jvmOrTestIssue, testExecutionContext);
    }

    @Override
    public void interceptTestMethod(  Invocation<Void> invocation
                                    , ReflectiveInvocationContext<Method> invocationContext
                                    , ExtensionContext extensionContext) throws Throwable {
        TestThreads.markCurrentThread();
        if (isTestMethodIntercepted(extensionContext)) {
            // Another instance measures the test, see isAlreadyInterceptedByAnotherInstance
            invocation.proceed();
            return;
        }
        markTestMethodIntercepted(extensionContext);
        TestExecutionContext testExecutionContext = getTestExecutionContext(extensionContext);
        if (testExecutionContext.isQuickPerfDisabled()) {
            invocation.proceed();
            return;
        }

        if(SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()) {
            executeTestMethodInNewJvmAndRecordPerformance(invocation, invocationContext, testExecutionContext);
            return;
        }

        TestToExecuteInNewJvm testToExecuteInNewJvm = TestToExecuteInNewJvm.buildFrom(extensionContext);
        JvmOrTestIssue jvmOrTestIssue = executeTestMethodAndRecordPerformance(invocation, invocationContext.getTargetClass(), invocationContext.getExecutable(), testExecutionContext, testToExecuteInNewJvm);
        processJvmOrTestIssue(jvmOrTestIssue, testExecutionContext);
    }

    // Called by JUnit 5.8 and later, JUnit 6 included. Its default implementation calls the 2-argument method in
    // JUnit 5.8 to 5.14, but only executes the dynamic test in JUnit 6: without this override, QuickPerf would check
    // no dynamic test on JUnit 6. Like the default implementation, it calls the 2-argument method, so that the
    // override of this method by a subclass is still called. JUnit 5.6 and 5.7, which have no
    // DynamicTestInvocationContext, never call it.
    @Override
    public void interceptDynamicTest(Invocation<Void> invocation
                                   , DynamicTestInvocationContext invocationContext
                                   , ExtensionContext extensionContext) throws Throwable {
        interceptDynamicTest(invocation, extensionContext);
    }

    // Called by JUnit 5.6 and 5.7, and by the 3-argument method: JUnit 5.8 deprecated this method in
    // InvocationInterceptor, and JUnit 6 removed it
    @SuppressWarnings("deprecation")
    @Override
    public void interceptDynamicTest(Invocation<Void> invocation, ExtensionContext extensionContext) throws Throwable {
        // Be careful that this method will be called by each dynamic test produced by a single test factory method.
        // The annotations of the test factory method apply to each of its dynamic tests. Each dynamic test has its own
        // TestExecutionContext, so its own recorders and working folder: the measures of the dynamic tests must not mix,
        // whether JUnit executes them one after the other or concurrently. When the annotations need a specific JVM,
        // the JVM of the dynamic test executes the test factory method again, and then only this dynamic test.
        TestThreads.markCurrentThread();
        if (isAlreadyInterceptedByAnotherInstance(extensionContext)) {
            invocation.proceed();
            return;
        }

        ExtensionContext testFactoryContext = findTestFactoryContext(extensionContext);
        Method testFactoryMethod = testFactoryContext.getRequiredTestMethod();
        TestExecutionContext testExecutionContext = TestExecutionContext.buildFrom(quickPerfConfigs
                                                            , testFactoryMethod
                                                            , DYNAMIC_TEST_ALLOCATION_OFFSET);
        extensionContext.getStore(NAMESPACE).put(TestExecutionContext.class, testExecutionContext);
        if (testExecutionContext.isQuickPerfDisabled()) {
            invocation.proceed();
            return;
        }

        if(SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()) {
            executeDynamicTestInNewJvmAndRecordPerformance(invocation, testExecutionContext);
            return;
        }

        Class<?> testClass = testFactoryContext.getRequiredTestClass();
        TestToExecuteInNewJvm testToExecuteInNewJvm = TestToExecuteInNewJvm.buildFrom(extensionContext);
        JvmOrTestIssue jvmOrTestIssue = executeTestMethodAndRecordPerformance(invocation, testClass, testFactoryMethod, testExecutionContext, testToExecuteInNewJvm);
        processJvmOrTestIssue(jvmOrTestIssue, testExecutionContext);
    }

    // JUnit registers an extension type once, but also registers the instance of a @RegisterExtension field: so
    // QuickPerfTestExtension can be registered twice, with @QuickPerfTest and such a field for example. The first instance
    // intercepting the dynamic test executes the other one when it executes the invocation, in the test JVM or in the
    // specific JVM. Only the first instance measures the dynamic test, otherwise the recorders of both would mix: the
    // SQL recorders are registered by type, for example.
    private boolean isAlreadyInterceptedByAnotherInstance(ExtensionContext dynamicTestContext) {
        // In the specific JVM, the first instance records the invocation before it starts recording the performance: this
        // check does not allocate inside its recording
        return     TestMethodInvocationInNewJvm.INSTANCE.isTestMethodInvoked()
                || getTestExecutionContext(dynamicTestContext) != null;
    }

    // The extension contexts of a dynamic test and of a dynamic container have no test method
    private static ExtensionContext findTestFactoryContext(ExtensionContext dynamicTestContext) {
        ExtensionContext extensionContext = dynamicTestContext;
        while (!extensionContext.getTestMethod().isPresent()) {
            extensionContext = extensionContext.getParent().get();
        }
        return extensionContext;
    }

    private void processJvmOrTestIssue(JvmOrTestIssue jvmOrTestIssue, TestExecutionContext testExecutionContext) throws Throwable {
        Throwable testIssueThrowable = jvmOrTestIssue.getTestIssue().asThrowable();
        if (testIssueThrowable instanceof TestAbortedBeforeTestMethodInNewJvm) {
            // The new JVM did not invoke the test method: there is no performance record to evaluate
            testExecutionContext.cleanResources();
            TestIssue testAbort = TestIssue.buildFrom(testIssueThrowable.getCause());
            quickPerfReporter.report(JvmOrTestIssue.buildFrom(testAbort)
                                   , Collections.<PerfIssuesToFormat>emptyList()
                                   , testExecutionContext);
            return;
        }

        SetOfAnnotationConfigs testAnnotationConfigs = quickPerfConfigs.getTestAnnotationConfigs();

        Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat
                = perfIssuesEvaluator.evaluatePerfIssuesIfNoJvmIssue(testAnnotationConfigs
                , testExecutionContext
                , jvmOrTestIssue);
        testExecutionContext.cleanResources();

        quickPerfReporter.report(jvmOrTestIssue
                               , groupOfPerfIssuesToFormat
                               , testExecutionContext);
    }

    private void executeTestMethodInNewJvmAndRecordPerformance(Invocation<Void> invocation, ReflectiveInvocationContext<Method> invocationContext, TestExecutionContext testExecutionContext) throws Throwable {
        Object[] args = invocationContext.getArguments().toArray();
        Object target = invocationContext.getTarget().orElse(null);
        Method method = makeAccessible(invocationContext.getExecutable());
        invocation.skip();//skip the invocation as we directly invoke the test method

        TestMethodInvocationInNewJvm testMethodInvocation = TestMethodInvocationInNewJvm.INSTANCE;
        testMethodInvocation.recordInvocation();

        performanceRecording.start(testExecutionContext);

        try {
            //directly invoke the method to lower the interaction between JUnit, other extensions and QuickPerf.
            method.invoke(target, args);
        } catch (InvocationTargetException invocationTargetException) {
            // As JUnit, throw what the test method threw: JUnit and the other extensions handle it as usual
            Throwable testMethodThrowable = invocationTargetException.getTargetException();
            testMethodInvocation.recordThrowable(testMethodThrowable);
            throw testMethodThrowable;
        } finally {
            performanceRecording.stop(testExecutionContext);
        }
    }

    @SuppressWarnings("deprecation")
    private Method makeAccessible(Method executable) {
        if(!executable.isAccessible()){
            executable.setAccessible(true);
        }
        return executable;
    }

    private void executeDynamicTestInNewJvmAndRecordPerformance(Invocation<Void> invocation, TestExecutionContext testExecutionContext) throws Throwable {
        TestMethodInvocationInNewJvm testMethodInvocation = TestMethodInvocationInNewJvm.INSTANCE;
        testMethodInvocation.recordInvocation();

        performanceRecording.start(testExecutionContext);

        try {
            // Unlike a test method, which QuickPerf directly invokes, the dynamic test is executed through the JUnit
            // invocation: the interceptors registered after QuickPerf are executed with it, and measured with it
            invocation.proceed();
        } catch (Throwable dynamicTestThrowable) {
            // As JUnit, throw what the dynamic test threw: JUnit and the other extensions handle it as usual
            testMethodInvocation.recordThrowable(dynamicTestThrowable);
            throw dynamicTestThrowable;
        } finally {
            performanceRecording.stop(testExecutionContext);
        }
    }

    private JvmOrTestIssue executeTestMethodAndRecordPerformance(Invocation<Void> invocation, Class<?> testClass, Method testMethod, TestExecutionContext testExecutionContext, TestToExecuteInNewJvm testToExecuteInNewJvm) {
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            JvmOrTestIssue jvmOrTestIssue = executeTestMethodInNewJvm(testClass, testMethod, testExecutionContext, testToExecuteInNewJvm);
            tryToSkipInvocation(invocation); // because the test is executed inside the 'newJvmTestLauncher'
            return jvmOrTestIssue;
        }
        TestIssue testIssue = executeTestMethodAndRecordPerformanceInSameJvm(invocation, testExecutionContext);
        return JvmOrTestIssue.buildFrom(testIssue);
    }

    private void tryToSkipInvocation(Invocation<Void> invocation) {
        try {
            invocation.skip();
        } catch(NoSuchMethodError noSuchMethodError) {
            System.err.println("[QUICK PERF] A JUnit 5 version equal to or greater than 5.6.0 is required.");
            throw noSuchMethodError;
        }
    }

    private JvmOrTestIssue executeTestMethodInNewJvm(Class<?> testClass, Method testMethod, TestExecutionContext testExecutionContext, TestToExecuteInNewJvm testToExecuteInNewJvm) {
        testToExecuteInNewJvm.saveIn(testExecutionContext.getWorkingFolder());
        NewJvmTestLauncher newJvmTestLauncher = NewJvmTestLauncher.INSTANCE;
        JvmOrTestIssue jvmOrTestIssue = newJvmTestLauncher.executeTestMethodInNewJvm(testClass
                                                                                   , testMethod
                                                                                   , testExecutionContext
                                                                                   , QuickPerfJunit5Core.class);
        Throwable testIssueThrowable = jvmOrTestIssue.getTestIssue().asThrowable();
        if (testIssueThrowable instanceof JvmError) {
            // The new JVM did not execute the test once: there is no performance record to evaluate
            JvmIssue jvmIssue = JvmIssue.buildFrom(testIssueThrowable.getMessage());
            return JvmOrTestIssue.buildFrom(jvmIssue);
        }
        return jvmOrTestIssue;
    }

    private TestIssue executeTestMethodAndRecordPerformanceInSameJvm(Invocation<Void> invocation, TestExecutionContext testExecutionContext) {
        performanceRecording.start(testExecutionContext);
        try {
            invocation.proceed();
            return TestIssue.NONE;
        } catch (Throwable throwable) {
            return TestIssue.buildFrom(throwable);
        } finally {
            performanceRecording.stop(testExecutionContext);
        }
    }

}
