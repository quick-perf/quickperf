/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.jvm.skip;

import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.ExpectMaxHeapAllocation;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class TestNGMethodSkippedInASpecificJvm {

    @ExpectMaxHeapAllocation(value = 1, unit = AllocationUnit.MEGA_BYTE)
    @Test
    public void test_method_skipped() {
        throw new SkipException("Skipped without allocating");
    }

}
