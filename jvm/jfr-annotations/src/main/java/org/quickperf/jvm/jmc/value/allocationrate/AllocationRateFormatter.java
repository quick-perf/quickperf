/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jmc.value.allocationrate;

import org.quickperf.jvm.allocation.ByteAllocationMeasureFormatter;

public class AllocationRateFormatter {

    public static final AllocationRateFormatter INSTANCE = new AllocationRateFormatter();

    private final ByteAllocationMeasureFormatter byteAllocationMeasureFormatter = ByteAllocationMeasureFormatter.INSTANCE;

    private AllocationRateFormatter() { }

    public String format(AllocationRate allocationRate) {

        if (allocationRate.isNone()) {
            return " ";
        }

        long allocationRateInBytesPerSecond = (long) allocationRate.getValueInBytesBySecond();

        return byteAllocationMeasureFormatter.shortFormat(allocationRateInBytesPerSecond, 0) + "/s";

    }



}
