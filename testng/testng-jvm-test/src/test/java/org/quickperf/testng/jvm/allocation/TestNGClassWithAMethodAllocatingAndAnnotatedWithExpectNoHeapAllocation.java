/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.jvm.allocation;

import org.quickperf.jvm.annotations.ExpectNoHeapAllocation;
import org.quickperf.jvm.annotations.JvmOptions;
import org.testng.annotations.Test;

import java.util.ArrayList;

public class TestNGClassWithAMethodAllocatingAndAnnotatedWithExpectNoHeapAllocation {

    @ExpectNoHeapAllocation
    @JvmOptions("-XX:+UseCompressedOops -XX:+UseCompressedClassPointers")
    @Test
    public void method_allocating() {
        ArrayList<Object> data = new ArrayList<>(100);
    }

}
