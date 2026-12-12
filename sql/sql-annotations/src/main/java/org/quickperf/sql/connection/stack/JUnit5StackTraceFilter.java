/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

public class JUnit5StackTraceFilter implements StackTraceFilter {

    public static final JUnit5StackTraceFilter INSTANCE = new JUnit5StackTraceFilter();

    @Override
    public PositionsFiltering filter(StackTraceElement[] stackElements) {
        int zeroPos = 0;
        int invokeMethodPos = extractInvokeMethodPos(stackElements);
        int junit5LastPos = extractJUnit5LastPos(stackElements, invokeMethodPos);
        return new PositionsFiltering(zeroPos, junit5LastPos);
    }

    private int extractInvokeMethodPos(StackTraceElement[] stackElements) {
        for (int pos = 0; pos < stackElements.length; pos++) {
            String stackTraceElementAsString = stackElements[pos].toString();
            if (stackTraceElementAsString.contains("org.junit.platform.commons.util.ReflectionUtils.invokeMethod")) {
                return pos;
            }
        }
        return 0;
    }

    private int extractJUnit5LastPos(StackTraceElement[] stackElements, int quickPerMethodPos) {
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
