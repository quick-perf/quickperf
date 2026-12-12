/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.rss;

import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.jvm.allocation.Allocation;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.allocation.ByteAllocationMeasureFormatter;
import org.quickperf.jvm.annotations.ExpectMaxRSS;

public class ExpectMaxRssPerfVerifier implements VerifiablePerformanceIssue<ExpectMaxRSS, ProcessStatus> {

    public static final VerifiablePerformanceIssue INSTANCE = new ExpectMaxRssPerfVerifier();

    private final ByteAllocationMeasureFormatter byteAllocationMeasureFormatter = ByteAllocationMeasureFormatter.INSTANCE;

    private ExpectMaxRssPerfVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(ExpectMaxRSS annotation, ProcessStatus processStatus) {

        Allocation maxExpectedRss = new Allocation(annotation.value(), annotation.unit());
        Allocation measuredRss = new Allocation(Double.valueOf(processStatus.getRssInKb()), AllocationUnit.KILO_BYTE);

        if (maxExpectedRss.isLessThan(measuredRss)) {

            String assertionMessage =
                              "Expected RSS to be less than "
                            + byteAllocationMeasureFormatter.format(maxExpectedRss)
                            + " but is " + byteAllocationMeasureFormatter.formatAndAppendAllocationInBytes(measuredRss) + ".";
            String description = assertionMessage + System.lineSeparator() + measuredRss.getComment();

            return new PerfIssue(description);

        }

        return PerfIssue.NONE;

    }
}