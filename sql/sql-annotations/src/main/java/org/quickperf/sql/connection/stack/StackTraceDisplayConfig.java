/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

import static java.util.Collections.emptyList;

public class StackTraceDisplayConfig {

    private StackTrace.StackDepth stackDepth;

    private Iterable<StackTraceFilter> stackTraceFilters;

    private StackTraceDisplayConfig() {}

    public static StackTraceDisplayConfig of( StackTrace.StackDepth stackDepth
                                            , Iterable<StackTraceFilter> stackTraceFilters) {
        StackTraceDisplayConfig stackTraceDisplayConfig = new StackTraceDisplayConfig();
        stackTraceDisplayConfig.stackDepth = stackDepth;
        stackTraceDisplayConfig.stackTraceFilters = stackTraceFilters;
        return stackTraceDisplayConfig;
    }

    public static StackTraceDisplayConfig noStackTrace() {
        StackTraceDisplayConfig stackTraceDisplayConfig = new StackTraceDisplayConfig();
        stackTraceDisplayConfig.stackDepth = StackTrace.StackDepth.NONE;
        stackTraceDisplayConfig.stackTraceFilters = emptyList();
        return stackTraceDisplayConfig;
    }

    public StackTraceElement[] format(StackTraceElement[] stackTraceElements) {
        StackTrace stackTrace = StackTrace.of(stackTraceElements);
        stackTrace.formatWith(this.stackTraceFilters, this.stackDepth);
        return stackTrace.getElements();
    }

    public boolean isStackTraceDisplayed() {
        return !StackTrace.StackDepth.NONE.equals(stackDepth);
    }

}
