/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.jvm.annotations.ExpectMaxHeapAllocation;

public class MaxHeapAllocationPerfVerifier implements VerifiablePerformanceIssue<ExpectMaxHeapAllocation, Allocation> {

    public static final VerifiablePerformanceIssue INSTANCE = new MaxHeapAllocationPerfVerifier();

    private final ByteAllocationMeasureFormatter byteAllocationMeasureFormatter = ByteAllocationMeasureFormatter.INSTANCE;

    private MaxHeapAllocationPerfVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(ExpectMaxHeapAllocation annotation, Allocation measuredAllocation) {

        Allocation maxExpectedAllocation = new Allocation(annotation.value(), annotation.unit());

        if(maxExpectedAllocation.isLessThan(measuredAllocation)) {

            String assertionMessage =
                      "Expected heap allocation (test method thread) to be less than "
                     + byteAllocationMeasureFormatter.format(maxExpectedAllocation)
                     + " but is " + byteAllocationMeasureFormatter.formatAndAppendAllocationInBytes(measuredAllocation) + ".";
            String description = assertionMessage + System.lineSeparator() + measuredAllocation.getComment();

            return new PerfIssue(description);
        }

        return PerfIssue.NONE;

    }

}
