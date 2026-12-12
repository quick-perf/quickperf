/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

public class JUnit4StackTraceFilter implements StackTraceFilter {

    public static final JUnit4StackTraceFilter INSTANCE = new JUnit4StackTraceFilter();

    @Override
    public PositionsFiltering filter(StackTraceElement[] stackElements) {
        int zeroPos = 0;
        int quickPerMethodPos = extractQuickPerfMethodPos(stackElements);
        int junit4LastPos = extractJUnit4LastPost(stackElements, quickPerMethodPos);
        return new PositionsFiltering(zeroPos, junit4LastPos);
    }

    private int extractQuickPerfMethodPos(StackTraceElement[] stackElements) {
        for (int pos = 0; pos < stackElements.length; pos++) {
            String stackTraceElementAsString = stackElements[pos].toString();
            if (stackTraceElementAsString.contains("org.quickperf.junit4.QuickPerfMethod")) {
                return pos;
            }
        }
        return 0;
    }

    private int extractJUnit4LastPost(StackTraceElement[] stackElements, int quickPerMethodPos) {
        for (int pos = (quickPerMethodPos - 1); pos > 0; pos--) {
            String stackTraceElementAsString = stackElements[pos].toString();
            if (!stackTraceElementAsString.startsWith("java")
             && !stackTraceElementAsString.startsWith("sun.reflect")) {
                return pos;
            }
        }
        return stackElements.length;
    }

}
