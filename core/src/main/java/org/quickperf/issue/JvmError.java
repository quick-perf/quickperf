/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

public class JvmError extends Error {

    public static JvmError buildFrom(String message) {
        JvmError jvmError = new JvmError(message);
        jvmError.resetStackTrace();
        return jvmError;
    }

    public static JvmError buildFrom(Exception e) {
        JvmError jvmError = new JvmError(e);
        jvmError.resetStackTrace();
        return jvmError;
    }

    private JvmError(String message) {
        super(message);
    }

    private JvmError(Exception e) {
        super(e);
    }

    private void resetStackTrace() {
        this.setStackTrace(new StackTraceElement[0]);
    }

}
