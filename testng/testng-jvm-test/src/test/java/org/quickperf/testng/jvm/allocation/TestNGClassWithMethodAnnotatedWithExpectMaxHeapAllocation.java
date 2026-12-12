/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.jvm.allocation;

import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.ExpectMaxHeapAllocation;
import org.quickperf.jvm.annotations.JvmOptions;
import org.testng.annotations.Test;

import java.util.ArrayList;

public class TestNGClassWithMethodAnnotatedWithExpectMaxHeapAllocation {

    @ExpectMaxHeapAllocation(value = 439, unit = AllocationUnit.BYTE)
    @JvmOptions("-XX:+UseCompressedOops -XX:+UseCompressedClassPointers")
    @Test
    public void array_list_with_size_100_should_allocate_440_bytes() {
       ArrayList<Object> data = new ArrayList<>(100);
    }

}
