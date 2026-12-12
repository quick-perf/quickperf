/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation;

import org.quickperf.measure.AbstractComparablePerfMeasure;

public class Allocation extends AbstractComparablePerfMeasure<Allocation> {

    public static final Allocation ZERO = Allocation.ofBytes(0);

    private static final String NO_COMMENT = "";

    private final Double value;

    private final AllocationUnit unit;

    private final String comment;

    public Allocation(Double value, AllocationUnit unit) {
        this.value = value;
        this.unit = unit;
        this.comment = NO_COMMENT;
    }

    public static Allocation ofBytes(long numberOfBytes) {
        return new Allocation(Double.valueOf(numberOfBytes), AllocationUnit.BYTE);
    }

    @Override
    public Double getValue() {
        return value;
    }

    @Override
    public AllocationUnit getUnit() {
        return unit;
    }

    @Override
    public String getComment() {
        return comment;
    }

    @Override
    public int compareTo(Allocation otherAllocation) {
        long valueInBytes = getValueInBytes();
        long otherValueInBytes = otherAllocation.getValueInBytes();
        return Long.compare(valueInBytes, otherValueInBytes);
    }

    public long getValueInBytes() {
        return (long) (value * unit.getValueInBytes());
    }

}
