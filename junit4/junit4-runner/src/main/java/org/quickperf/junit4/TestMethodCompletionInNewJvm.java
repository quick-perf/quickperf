/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit4;

/**
 * The new JVM executes one test. There, {@link QuickPerfMethod} records whether the test method completed: it returned,
 * or threw the exception expected by <code>@Test(expected = ...)</code>, other than a failing assumption.
 * {@link JUnit4TestRunner} reads it once JUnit has executed the test.
 */
class TestMethodCompletionInNewJvm {

    static final TestMethodCompletionInNewJvm INSTANCE = new TestMethodCompletionInNewJvm();

    // Written by the thread executing the test method, read by the thread that started JUnit
    private volatile boolean testMethodCompleted;

    private TestMethodCompletionInNewJvm() { }

    void record(boolean testMethodCompleted) {
        this.testMethodCompleted = testMethodCompleted;
    }

    boolean isTestMethodCompleted() {
        return testMethodCompleted;
    }

}
