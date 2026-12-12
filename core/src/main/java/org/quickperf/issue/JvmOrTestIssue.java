/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

public class JvmOrTestIssue {

    public static final JvmOrTestIssue NONE = new JvmOrTestIssue();

    private TestIssue testIssue = TestIssue.NONE;

    private JvmIssue jvmIssue = JvmIssue.NONE;

    private JvmOrTestIssue() { }

    public JvmIssue getJvmIssue() {
        return jvmIssue;
    }

    public TestIssue getTestIssue() {
        return testIssue;
    }

    public boolean hasJvmIssue() {
        return jvmIssue != JvmIssue.NONE;
    }

    public static JvmOrTestIssue buildFrom(TestIssue testIssue) {
        JvmOrTestIssue jvmOrTestIssue = new JvmOrTestIssue();
        jvmOrTestIssue.testIssue = testIssue;
        return jvmOrTestIssue;
    }

    public static JvmOrTestIssue buildFrom(JvmIssue jvmIssue) {
        JvmOrTestIssue jvmOrTestIssue = new JvmOrTestIssue();
        jvmOrTestIssue.jvmIssue = jvmIssue;
        return jvmOrTestIssue;
    }

}
