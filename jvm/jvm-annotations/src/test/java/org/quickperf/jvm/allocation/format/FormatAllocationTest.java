/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation.format;

import org.junit.Test;
import org.quickperf.jvm.allocation.Allocation;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.allocation.ByteAllocationMeasureFormatter;

import static org.assertj.core.api.Assertions.assertThat;

public class FormatAllocationTest {

    private final ByteAllocationMeasureFormatter formatter = ByteAllocationMeasureFormatter.INSTANCE;

    @Test
    public void
    should_format_bytes_to_100_0_kilo_bytes() {

        // GIVEN
        Allocation allocation = Allocation.ofBytes(100 * 1024);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("100.00 Kilo bytes");

    }

    @Test public void
    should_format_bytes_to_mega_byte() {

        // GIVEN
        Allocation allocation = Allocation.ofBytes(1024 * 1024);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("1.00 Mega bytes");

    }

    @Test public void
    should_format_bytes_to_100_0_mega_bytes() {

        // GIVEN
        Allocation allocation = Allocation.ofBytes(100 * 1024 * 1024);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("100.00 Mega bytes");

    }

    @Test public void
    should_format_bytes_to_1_0_giga_byte() {

        // GIVEN
        Allocation allocation = Allocation.ofBytes(1024 * 1024 * 1024);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("1.00 Giga bytes");

    }

    @Test public void
    should_format_bytes_to_10_0_giga_bytes() {

        // GIVEN
        Allocation allocation = Allocation.ofBytes(10L * 1024 * 1024 * 1024);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("10.00 Giga bytes");

    }

    @Test public void
    should_format_bytes_to_100_0_giga_bytes() {

        // GIVEN
        Allocation allocation = Allocation.ofBytes(100L * 1024 * 1024 * 1024);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("100.00 Giga bytes");

    }

    @Test public void
    should_format_bytes_to_1023_bytes_without_byte_suffix() {

        // GIVEN
        long lessThanAKilobyte = 1023;
        Allocation allocation = Allocation.ofBytes(lessThanAKilobyte);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("1023 bytes");

    }

    @Test public void
    should_format_bytes_to_1024_bytes_with_byte_suffix() {

        // GIVEN
        long exactlyOneKilobyte = 1024;
        Allocation allocation = Allocation.ofBytes(exactlyOneKilobyte);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("1.00 Kilo bytes");

    }

    @Test public void
    should_format_giga_bytes_allocation() {

        // GIVEN
        Allocation allocation = new Allocation(1D, AllocationUnit.GIGA_BYTE);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        // pas suffix
        assertThat(formattedAllocation).isEqualTo("1.00 Giga bytes");

    }

    @Test public void
    should_format_kilo_bytes_to_megabytes() {

        // GIVEN
        Allocation allocation = new Allocation(1024D, AllocationUnit.KILO_BYTE);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("1.00 Mega bytes");

    }

    @Test public void
    should_format_kilo_bytes_to_giga_bytes() {

        // GIVEN
        Allocation allocation = new Allocation(1024 * 1024D, AllocationUnit.KILO_BYTE);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("1.00 Giga bytes");

    }

    @Test public void
    should_convert_mega_bytes_to_giga_bytes() {

        // GIVEN
        Allocation allocation = new Allocation(1024D, AllocationUnit.MEGA_BYTE);

        // WHEN
        String formattedAllocation = formatter.format(allocation);

        // THEN
        assertThat(formattedAllocation).isEqualTo("1.00 Giga bytes");

    }    

}
