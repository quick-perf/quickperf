/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr;

import org.quickperf.jvm.JVM;

class UnableToProfileJvmWithJdkFlightRecorder extends RuntimeException {

    UnableToProfileJvmWithJdkFlightRecorder() {
        super(buildMessage());
    }

    private static String buildMessage() {

        String pointingRight = "\uD83D\uDC49";

        return    System.lineSeparator()
                + "\t * JDK Flight Recorder profiling is available with "
                + System.lineSeparator()
                + "\t \t * OpenJDK JDK >= 11"
                + System.lineSeparator()
                + "\t\t * OpenJDK JDK 8 with a version greater than u262/u272 (following vendors)"
                + System.lineSeparator()
                + "\t\t   " + pointingRight + " Article from Marcus Hirt giving details: http://hirt.se/blog/?p=1235"
                + System.lineSeparator()
                + "\t\t * Oracle JDK >= 1.7u40"
                + System.lineSeparator()
                + "\t * Used JVM: " + JVM.INSTANCE.toString()
                ;
    }

}
