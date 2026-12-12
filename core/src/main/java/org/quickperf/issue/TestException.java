/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

public class TestException extends Exception {

    private TestException(String message) {
        super(message);
    }

    public static TestException buildFrom(String message) {
        TestException testException = new TestException(message);
        resetStackTraceOf(testException);
        return testException;
    }

    private static void resetStackTraceOf(Throwable cause) {
        cause.setStackTrace(new StackTraceElement[0]);
    }

}
