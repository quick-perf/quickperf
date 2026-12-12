/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AllocationTest {


    @Test
    public void get_value_of_one_giga_byte() {

        long numberOfBytes = 1024L * 1024 * 1024;

        Allocation oneGigaByte = Allocation.ofBytes(numberOfBytes);

        assertThat(oneGigaByte.getValueInBytes()).isEqualTo(numberOfBytes);

    }

    @Test
    public void get_value_of_five_hundred_giga_byte() {

        long numberOfBytes = 500L * 1024 * 1024 * 1024;

        Allocation oneGigaByte = Allocation.ofBytes(numberOfBytes);

        assertThat(oneGigaByte.getValueInBytes()).isEqualTo(numberOfBytes);

    }

}
