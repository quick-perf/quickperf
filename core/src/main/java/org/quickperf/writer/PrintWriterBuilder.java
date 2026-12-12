/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.writer;

import java.io.PrintWriter;
import java.io.Writer;

public class PrintWriterBuilder {

    public static final PrintWriterBuilder INSTANCE = new PrintWriterBuilder();

    private PrintWriterBuilder() { }

    public PrintWriter buildPrintWriterFrom(Class<? extends WriterFactory> writerFactoryClass) {
        PrintWriter pw;
        try {
            WriterFactory writerFactory = writerFactoryClass.getConstructor().newInstance();
            Writer writer = writerFactory.buildWriter();
            pw = new PrintWriter(writer);
        } catch (Exception e) {
            System.out.printf("Unexpected exception while building the writer factory [%s]\n", writerFactoryClass.getName());
            e.printStackTrace(System.out);
            System.out.println("Messages will be sent to System.out");
            pw = DefaultWriterFactory.SystemOutPrintWriterInstance.INSTANCE.getSystemOutPrintWriter();
        }
        return pw;
    }

}
