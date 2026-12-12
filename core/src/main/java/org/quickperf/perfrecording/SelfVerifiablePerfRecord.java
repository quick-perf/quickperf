/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.perfrecording;

import org.quickperf.issue.PerfIssue;

/**
 * A {@link PerfRecord} able to tell whether the recording itself can be
 * trusted, independently of the annotations verified against it. A result
 * other than {@link PerfIssue#NONE} fails the test even if every
 * annotation-level verification passes. The issue is reported before the
 * annotation-level issues; an issue with the same description reported by
 * several records of a test is reported once, preferably with a record
 * formatting its perf issues itself.
 */
public interface SelfVerifiablePerfRecord extends PerfRecord {

    PerfIssue verifyRecord();

}
