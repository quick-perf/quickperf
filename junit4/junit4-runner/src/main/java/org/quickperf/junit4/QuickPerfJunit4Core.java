/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit4;

import org.quickperf.testlauncher.TestRunnerFromMain;
import org.quickperf.testlauncher.TestRunnerFromMain.FrameworkTestRunner;

class QuickPerfJunit4Core {

    public static void main(String... args) throws ClassNotFoundException {

        FrameworkTestRunner jUnit4TestRunner = new JUnit4TestRunner();

        TestRunnerFromMain.INSTANCE.executeTestMethod(jUnit4TestRunner, args);

    }

}
