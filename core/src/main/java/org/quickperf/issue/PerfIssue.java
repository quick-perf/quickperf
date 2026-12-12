/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.issue;

public class PerfIssue {

    public static final PerfIssue NONE = new PerfIssue("No performance issue.");

    private final String description;

    public PerfIssue(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }

}
