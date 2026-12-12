/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;

import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

public class FormatExecutionTimeAndAppendNsTest {

    private final ExecutionTimeFormatter formatter = ExecutionTimeFormatter.INSTANCE;

    @Test public void
    should_format_nano_seconds() {
        ExecutionTime executionTime = new ExecutionTime(100, TimeUnit.NANOSECONDS);
        assertThat(formatter.formatAndAppendNanoSeconds(executionTime))
                .isEqualTo("100 ns");
    }

    @Test public void
    should_format_three_thousand_and_two_nano_seconds() {
        assertThat(formatter.formatAndAppendNanoSeconds(new ExecutionTime(3_002, TimeUnit.NANOSECONDS)))
                .isEqualTo("3 µs 2 ns (3 002 ns)");
    }

    @Test public void
    should_format_to_one_second_with_nanoseconds_appended() {
        assertThat(formatter.formatAndAppendNanoSeconds(new ExecutionTime(999_999_500, TimeUnit.NANOSECONDS)))
                .isEqualTo("1 s 0 ms (999 999 500 ns)");
    }

    @Test public void
    should_format_to_minutes_seconds_with_nanoseconds_appended() {
        long oneBillion = (long) Math.pow(10, 9);
        assertThat(formatter.formatAndAppendNanoSeconds(new ExecutionTime(((3 * 60) + 12) * oneBillion + 27, TimeUnit.NANOSECONDS)))
                .isEqualTo("3 m 12 s 0 ms (192 000 000 027 ns)");
    }

}
