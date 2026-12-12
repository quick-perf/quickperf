/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit6;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class JvmAnnotationsTest {

    // The warning about the global annotations needing a dedicated JVM: Maven Surefire shows no report entry, so the
    // console is where Maven users see it, once per JVM
    @Test
    void should_print_the_warning_once() {

        // GIVEN
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8);
        AtomicBoolean printed = new AtomicBoolean();

        // WHEN
        JvmAnnotations.printOnce("a warning", printStream, printed);
        JvmAnnotations.printOnce("a warning", printStream, printed);

        // THEN
        assertThat(output.toString(StandardCharsets.UTF_8)).isEqualTo("a warning" + System.lineSeparator());

    }

}
