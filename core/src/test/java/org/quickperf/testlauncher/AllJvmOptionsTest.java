/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testlauncher;

import org.junit.Test;
import org.mockito.Mockito;
import org.quickperf.WorkingFolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class AllJvmOptionsTest {

    @Test
    public void jvm_options_should_be_unique() {

        // GIVEN
        String flightRecorderOptionAsString = "-XX:+FlightRecorder";
        List<JvmOption> jvmOptions =
                Arrays.asList(  new JvmOption(flightRecorderOptionAsString)
                        , new JvmOption(flightRecorderOptionAsString)
                );

        // WHEN
        AllJvmOptions allJvmOptions = new AllJvmOptions.Builder()
                .addOptions(jvmOptions)
                .build();

        // THEN
        WorkingFolder workingFolder = Mockito.mock(WorkingFolder.class);
        assertThat(allJvmOptions.asStrings(workingFolder)).containsOnlyOnce(flightRecorderOptionAsString);

    }

    @Test public void
    should_respect_order_of_jvm_options() {

        // GIVEN
        List<JvmOption> jvmOptions = new ArrayList<>();
        jvmOptions.add(new JvmOption("-XX:+UnlockDiagnosticVMOptions"));
        jvmOptions.add(new JvmOption("-XX:+DebugNonSafepoints"));

        // WHEN
        AllJvmOptions allJvmOptions = new AllJvmOptions.Builder()
                                      .addOptions(jvmOptions)
                                      .build();

        // THEN
        WorkingFolder workingFolder = Mockito.mock(WorkingFolder.class);
        List<String> jvmOptionsAsString = allJvmOptions.asStrings(workingFolder);
        assertThat(jvmOptionsAsString.get(0)).isEqualTo("-XX:+UnlockDiagnosticVMOptions");
        assertThat(jvmOptionsAsString.get(1)).isEqualTo("-XX:+DebugNonSafepoints");

    }

}