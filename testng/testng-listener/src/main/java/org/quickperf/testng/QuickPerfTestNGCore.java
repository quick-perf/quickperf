/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng;

import org.quickperf.testlauncher.TestRunnerFromMain;

class QuickPerfTestNGCore {

    public static void main(String[] args) throws ClassNotFoundException {

        TestNGTestRunner testNGTestRunner = new TestNGTestRunner();

        TestRunnerFromMain.INSTANCE.executeTestMethod(testNGTestRunner, args);

    }

}
