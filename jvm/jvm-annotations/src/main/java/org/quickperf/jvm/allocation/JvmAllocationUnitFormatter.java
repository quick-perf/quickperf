/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation;

public class JvmAllocationUnitFormatter {

    public static final JvmAllocationUnitFormatter INSTANCE = new JvmAllocationUnitFormatter();

    private JvmAllocationUnitFormatter() {}

    public String format(AllocationUnit allocationUnit) {
        if(AllocationUnit.MEGA_BYTE.equals(allocationUnit)) {
            return "m";
        } else if (AllocationUnit.KILO_BYTE.equals(allocationUnit)) {
            return "k";
        } else if (AllocationUnit.GIGA_BYTE.equals(allocationUnit)) {
            return "g";
        }
        return "";
    }
}
