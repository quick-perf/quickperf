/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jmc.value.allocationrate;

public class AllocationRate {

    public static final AllocationRate NONE = new AllocationRate();

    private AllocationRate() { }

    private long totalAllocationInBytes;

    private double allocationDurationInMs;

    public AllocationRate(long totalAllocationInBytes, double allocationDurationInMs) {
        this.totalAllocationInBytes = totalAllocationInBytes;
        this.allocationDurationInMs = allocationDurationInMs;
    }

    public double getValueInBytesBySecond() {
        return (totalAllocationInBytes / allocationDurationInMs) * 1000;
    }

    public boolean isNone() {
        return this == NONE;
    }

}
