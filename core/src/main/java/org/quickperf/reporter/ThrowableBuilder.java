/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.reporter;

import org.quickperf.issue.TestIssue;
import org.quickperf.issue.PerfIssuesToFormat;

import java.util.Collection;

class ThrowableBuilder {

    private ThrowableBuilder() { }

    static AssertionError buildPerfIssuesAssertionError(Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat) {
        String perfIssuesDescription = numberOfPerfIssuesAsString(groupOfPerfIssuesToFormat)
                                     + convertPerfIssuesToString(groupOfPerfIssuesToFormat);
        AssertionError assertionError = new AssertionError(perfIssuesDescription);
        StackTraceElement[] emptyStack = new StackTraceElement[0];
        assertionError.setStackTrace(emptyStack);
        return assertionError;
    }

    private static String numberOfPerfIssuesAsString(Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat) {

        int numberOfPerfIssues = 0;
        for (PerfIssuesToFormat perfIssuesToFormat : groupOfPerfIssuesToFormat) {
            numberOfPerfIssues += perfIssuesToFormat.getNumberOfPerfIssues();
        }

        if (numberOfPerfIssues == 1) {
            return "a performance-related property is not respected";
        }

        return numberOfPerfIssues + " performance-related properties are not respected";

    }

    private static String convertPerfIssuesToString(Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat) {
        StringBuilder sb = new StringBuilder();
        for (PerfIssuesToFormat perfIssuesToFormat : groupOfPerfIssuesToFormat) {
            sb.append(System.lineSeparator());
            sb.append(System.lineSeparator());
            sb.append(perfIssuesToFormat.format());
        }
        return sb.toString();
    }

    static AssertionError buildFunctionalIssueAndPerfIssuesAssertionError(TestIssue testIssue, Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat) {

        Throwable throwable = testIssue.asThrowable();

        String message = buildBusinessIssueAndPerfIssuesMessage(throwable, groupOfPerfIssuesToFormat);

        AssertionError assertionError = new AssertionError(message, throwable.getCause());

        assertionError.setStackTrace(throwable.getStackTrace());

        return assertionError;

    }

    private static String buildBusinessIssueAndPerfIssuesMessage(Throwable throwable, Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat) {

        StringBuilder sb = new StringBuilder();

        sb.append("Performance-related and functional properties not respected");

        sb.append(System.lineSeparator());
        sb.append(System.lineSeparator());
        sb.append("PERFORMANCE-RELATED PROPERTIES(S)");
        String perfIssuesDescription = convertPerfIssuesToString(groupOfPerfIssuesToFormat);
        sb.append(perfIssuesDescription);

        sb.append(System.lineSeparator());
        sb.append(System.lineSeparator());
        sb.append("FUNCTIONAL PROPERTY");
        sb.append(System.lineSeparator());
        String businessMessage = throwable.getMessage();
        sb.append(businessMessage);

        return sb.toString();

    }

}
