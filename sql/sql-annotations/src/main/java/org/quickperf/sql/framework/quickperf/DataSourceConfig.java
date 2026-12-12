/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.QuickPerfSuggestion;

public class DataSourceConfig implements QuickPerfSuggestion {

    @Override
    public String getMessage() {

        String possibleConfigIssue =
                  System.lineSeparator()
                + "No SQL execution is detected."
                + System.lineSeparator()
                + "QuickPerf uses a proxy on the data source to intercept the SQL executions."
                + System.lineSeparator();

        QuickPerfSuggestion frameworkConfig
                = DataSourceFrameworkConfigFactory.makeFrom(ClassPath.INSTANCE);

        return    possibleConfigIssue
                + System.lineSeparator()
                + frameworkConfig.getMessage()
                + System.lineSeparator()
                + System.lineSeparator();

    }

}