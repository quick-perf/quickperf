/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation;

import org.junit.Test;
import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.jvm.annotations.ExpectMaxHeapAllocation;
import org.quickperf.jvm.annotations.JvmAnnotationBuilder;

import static org.assertj.core.api.Assertions.assertThat;

public class MaxHeapAllocationPerfVerifierTest {

    @Test
    public void should_return_a_perf_issue_if_heap_allocation_is_greater_than_expected() {

        // GIVEN
        ExpectMaxHeapAllocation annotation = JvmAnnotationBuilder.expectMaxHeapAllocation(3.75 * 1024
                                                                                        , AllocationUnit.MEGA_BYTE);

        // 3.75 giga bytes
        Allocation measuredAllocation = Allocation.ofBytes(4724464025L);

        // WHEN
        VerifiablePerformanceIssue maxHeapAllocationPerfIssueVerifier = MaxHeapAllocationPerfVerifier.INSTANCE;

        @SuppressWarnings("unchecked")
        PerfIssue perfIssue = maxHeapAllocationPerfIssueVerifier.verifyPerfIssue(annotation, measuredAllocation);

        // THEN
        assertThat(perfIssue).isNotEqualTo(PerfIssue.NONE);
        String description = perfIssue.getDescription();
        assertThat(description).contains("Expected heap allocation (test method thread) to be less than 3.75 Giga bytes but is 4.40 Giga bytes (4 724 464 025 bytes).");

    }

}