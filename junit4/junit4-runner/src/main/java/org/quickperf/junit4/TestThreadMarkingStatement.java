/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit4;

import org.junit.runners.model.Statement;
import org.quickperf.perfrecording.TestThreads;

/**
 * Marks the thread evaluating it as a test thread, then evaluates the wrapped
 * statement. JUnit may evaluate a statement of a test on another thread than
 * the one running the test: a thread started by {@code @Test(timeout = ...)}
 * or by a {@code Timeout} rule, for example.
 *
 * @see TestThreads
 */
public class TestThreadMarkingStatement extends Statement {

    private final Statement next;

    public TestThreadMarkingStatement(Statement next) {
        this.next = next;
    }

    @Override
    public void evaluate() throws Throwable {
        TestThreads.markCurrentThread();
        next.evaluate();
    }

}
