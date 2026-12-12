/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5;

/**
 * The new JVM executes one test. There, the QuickPerf extension records whether it executed the test method or the
 * dynamic test, and what this test threw. {@link JUnit5TestRunner} reads it once JUnit has executed the test.
 */
class TestMethodInvocationInNewJvm {

    static final TestMethodInvocationInNewJvm INSTANCE = new TestMethodInvocationInNewJvm();

    // Written by the thread executing the test method, read by the thread that started JUnit
    private volatile boolean testMethodInvoked;

    private volatile Throwable testMethodThrowable;

    private TestMethodInvocationInNewJvm() { }

    void recordInvocation() {
        testMethodInvoked = true;
    }

    void recordThrowable(Throwable throwable) {
        testMethodThrowable = throwable;
    }

    boolean isTestMethodInvoked() {
        return testMethodInvoked;
    }

    Throwable getTestMethodThrowable() {
        return testMethodThrowable;
    }

}
