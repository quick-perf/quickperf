/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit4;

import org.junit.runners.model.Statement;

/**
 * In the new JVM, wraps the <code>@Before</code> methods, the test method and the <code>@After</code> methods. A rule
 * retrying the test evaluates this statement again: an abort of a <code>@Before</code> method must not be taken for an
 * abort thrown after the test method of a previous attempt.
 *
 * @see TestMethodCompletionInNewJvm
 */
class TestMethodCompletionResettingStatement extends Statement {

    private final Statement junitAfters;

    TestMethodCompletionResettingStatement(Statement junitAfters) {
        this.junitAfters = junitAfters;
    }

    @Override
    public void evaluate() throws Throwable {
        TestMethodCompletionInNewJvm.INSTANCE.record(false);
        junitAfters.evaluate();
    }

}
