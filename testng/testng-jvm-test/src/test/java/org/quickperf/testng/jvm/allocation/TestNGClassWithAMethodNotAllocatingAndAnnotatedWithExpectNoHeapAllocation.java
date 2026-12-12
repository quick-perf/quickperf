/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.jvm.allocation;

import org.quickperf.jvm.annotations.ExpectNoHeapAllocation;
import org.quickperf.jvm.annotations.JvmOptions;
import org.testng.annotations.Test;

public class TestNGClassWithAMethodNotAllocatingAndAnnotatedWithExpectNoHeapAllocation {

    @ExpectNoHeapAllocation
    @JvmOptions("-XX:+UseCompressedOops -XX:+UseCompressedClassPointers")
    @Test
    public void method_without_allocation() {
    }

}
