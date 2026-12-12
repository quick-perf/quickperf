/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.sql.connection.stack.StackTraceDisplayConfig;

import java.io.PrintWriter;

public class ProfilingParameters {

    private final Level level;

    private final PrintWriter printWriter;

    private final StackTraceDisplayConfig stacktracedisplayConfig;

    public ProfilingParameters( Level level
                              , StackTraceDisplayConfig stacktracedisplayConfig
                              , PrintWriter printWriter) {
        this.level = level;
        this.stacktracedisplayConfig = stacktracedisplayConfig;
        this.printWriter = printWriter;
    }

    public Level getLevel() {
        return level;
    }

    public StackTraceDisplayConfig getStackTraceDisplayConfig() {
        return stacktracedisplayConfig;
    }

    public PrintWriter getPrintWriter() {
        return printWriter;
    }

}
