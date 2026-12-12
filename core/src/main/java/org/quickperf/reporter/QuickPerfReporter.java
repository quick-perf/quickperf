/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.reporter;

import org.quickperf.issue.JvmOrTestIssue;
import org.quickperf.issue.PerfIssuesToFormat;
import org.quickperf.TestExecutionContext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class QuickPerfReporter {

    public static final QuickPerfReporter INSTANCE = new QuickPerfReporter();

    private final ConsoleReporter consoleReporter = ConsoleReporter.INSTANCE;

    private final IssueThrower issueThrower = IssueThrower.INSTANCE;

    private QuickPerfReporter() { }

    public void report(JvmOrTestIssue jvmOrTestIssue
                     , Collection<PerfIssuesToFormat> groupOfPerfIssuesToFormat
                     , TestExecutionContext testExecutionContext) throws Throwable {

        if(testExecutionContext.areQuickPerfAnnotationsToBeDisplayed()) {
            consoleReporter.displayQuickPerfAnnotations(testExecutionContext.getPerfAnnotations());
        }

        if (testExecutionContext.isQuickPerfDebugMode()) {
            List<String> jvmOptions = testExecutionContext.getJvmOptions() == null ? new ArrayList<String>() : testExecutionContext.getJvmOptions().asStrings(testExecutionContext.getWorkingFolder());
            consoleReporter.displayQuickPerfDebugInfos(jvmOptions);
        }

        issueThrower.throwIfNecessary(jvmOrTestIssue, groupOfPerfIssuesToFormat);

    }

}
