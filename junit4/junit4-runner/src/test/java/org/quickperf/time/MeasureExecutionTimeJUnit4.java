/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.quickperf.annotation.MeasureExecutionTime;
import org.quickperf.junit4.QuickPerfJUnitRunner;

@RunWith(QuickPerfJUnitRunner.class)
public class MeasureExecutionTimeJUnit4 {

    @MeasureExecutionTime
    @Test
    public void test_during_about_one_second() throws InterruptedException {
        Thread.sleep(1_000L);
    }

}
