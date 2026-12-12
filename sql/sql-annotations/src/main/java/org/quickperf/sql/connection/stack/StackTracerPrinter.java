/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

import java.io.PrintWriter;

public class StackTracerPrinter {

    private PrintWriter printWriter;

    public StackTracerPrinter(PrintWriter printWriter) {
        this.printWriter = printWriter;
    }

    public void printStackTrace(StackTraceElement[] stackElementsToDisplay) {
        for (StackTraceElement stackTraceElement : stackElementsToDisplay) {
            printWriter.println("\t" + stackTraceElement);
            printWriter.flush();
        }
    }

}
