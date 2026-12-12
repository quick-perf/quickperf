/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm;

import org.junit.Test;
import org.quickperf.jvm.annotations.JvmOptions;
import org.quickperf.testlauncher.JvmOption;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JvmOptionConverterTest {

    private final JvmOptionConverter jvmOptionConverter = JvmOptionConverter.INSTANCE;

    @Test public void
    should_return_jvm_option_objects_from_jvm_options_as_a_string() {

        // GIVEN
        JvmOptions jvmOptionsAsAnnotation = mock(JvmOptions.class);
        when(jvmOptionsAsAnnotation.value()).thenReturn(" -XX:+UseCompressedOops   -XX:+UseCompressedClassPointers  ");

        // WHEN
        List<JvmOption> jvmOptions = jvmOptionConverter.jvmOptionFrom(jvmOptionsAsAnnotation);

        // THEN
        assertThat(jvmOptions).hasSize(2);

        JvmOption firstJvmOption = jvmOptions.get(0);
        assertThat(firstJvmOption.asString()).isEqualTo("-XX:+UseCompressedOops");

        JvmOption secondJvmOption = jvmOptions.get(1);
        assertThat(secondJvmOption.asString()).isEqualTo("-XX:+UseCompressedClassPointers");

    }

}