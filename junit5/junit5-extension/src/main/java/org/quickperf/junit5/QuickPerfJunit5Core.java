/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5;

import org.quickperf.testlauncher.TestRunnerFromMain;

class QuickPerfJunit5Core {

    public static void main(String... args) throws ClassNotFoundException {

        JUnit5TestRunner jUnit5TestRunner = new JUnit5TestRunner();

        TestRunnerFromMain.INSTANCE.executeTestMethod(jUnit5TestRunner, args);

    }

}
