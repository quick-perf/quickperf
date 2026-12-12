/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

public class JvmIssue {

    public static final JvmIssue NONE = new JvmIssue();

    private JvmError jvmError;

    private JvmIssue() { }

    public boolean isNone() {
        return this == JvmIssue.NONE;
    }

    public static JvmIssue buildFrom(String errorMessage) {
        JvmIssue jvmIssue = new JvmIssue();
        jvmIssue.jvmError = JvmError.buildFrom(errorMessage);
        return jvmIssue;
    }

    public static JvmIssue buildFrom(Exception e) {
        JvmIssue jvmIssue = new JvmIssue();
        jvmIssue.jvmError = JvmError.buildFrom(e);
        return jvmIssue;
    }

    public Throwable asThrowable() {
        return jvmError;
    }

}
