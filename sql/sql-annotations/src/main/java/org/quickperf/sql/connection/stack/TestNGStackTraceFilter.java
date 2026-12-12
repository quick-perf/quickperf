/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

public class TestNGStackTraceFilter implements StackTraceFilter {

    public static final TestNGStackTraceFilter INSTANCE = new TestNGStackTraceFilter();

    @Override
    public PositionsFiltering filter(StackTraceElement[] stackElements) {
        int zeroPos = 0;
        int quickPerfTestNGListenerPos = extractQuickPerfTestNGListenerPos(stackElements);
        int testNGLastPos = extractTestNGLastPos(stackElements, quickPerfTestNGListenerPos);
        return new PositionsFiltering(zeroPos, testNGLastPos);
    }

    private int extractQuickPerfTestNGListenerPos(StackTraceElement[] stackElements) {
        for (int pos = 0; pos < stackElements.length; pos++) {
            String stackTraceElementAsString = stackElements[pos].toString();
            if (stackTraceElementAsString.contains("org.quickperf.testng.QuickPerfTestNGListener")) {
                return pos;
            }
        }
        return (short) 0;
    }

    private int extractTestNGLastPos(StackTraceElement[] stackElements, int quickPerfTestNGListenerPos) {
        for (int pos = (quickPerfTestNGListenerPos - 1); pos > 0; pos--) {
            String stackTraceElementAsString = stackElements[pos].toString();
            if (!stackTraceElementAsString.startsWith("java")
             && !stackTraceElementAsString.startsWith("org.testng")
             && !stackTraceElementAsString.startsWith("sun.reflect")) {
                return pos;
            }
        }
        return stackElements.length;
    }

}
