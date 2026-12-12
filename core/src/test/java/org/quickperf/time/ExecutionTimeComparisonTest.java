/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;


import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

public class ExecutionTimeComparisonTest {

    @Test public void
    one_hour_should_be_greater_than_one_second() {
        ExecutionTime oneHour = new ExecutionTime(1, TimeUnit.HOURS);
        ExecutionTime oneSecond = new ExecutionTime(1, TimeUnit.SECONDS);
        assertThat(oneHour.isGreaterThan(oneSecond)).isTrue();
    }

    @Test public void
    one_second_should_be_less_than_one_hour() {
        ExecutionTime oneSecond = new ExecutionTime(1, TimeUnit.SECONDS);
        ExecutionTime oneHour = new ExecutionTime(1, TimeUnit.HOURS);
        assertThat(oneSecond.isLessThan(oneHour)).isTrue();
    }

    @Test public void
    same() {
        ExecutionTime oneSecond = new ExecutionTime(1, TimeUnit.SECONDS);
        ExecutionTime oneSecondBis = new ExecutionTime(1, TimeUnit.SECONDS);
        assertThat(oneSecond.isEqualTo(oneSecondBis)).isTrue();
    }

}