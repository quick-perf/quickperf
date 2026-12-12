/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class AllocationUnitTest {

    @Test public void
    should_get_value_in_bytes() {
        long numberOfBytesInGigabytes = AllocationUnit.GIGA_BYTE.getValueInBytes();
        long expected = 1073741824;
        assertThat(numberOfBytesInGigabytes).isEqualTo(expected);
    }

}