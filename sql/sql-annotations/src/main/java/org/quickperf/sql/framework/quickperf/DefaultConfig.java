/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.quickperf.sql.framework.QuickPerfSuggestion;

class DefaultConfig implements QuickPerfSuggestion {

    @Override
    public String getMessage() {
        return    "Try to create the  proxy with QuickPerfSqlDataSourceBuilder and to use it "
                + System.lineSeparator() + "in the test, as shown in the following example:"
                + System.lineSeparator()
                + System.lineSeparator() + "\t\timport net.ttddyy.dsproxy.support.ProxyDataSource;"
                + System.lineSeparator() + "\t\timport org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder;"
                + System.lineSeparator()
                + System.lineSeparator() + "\t\tDataSource dataSource = ...;"
                + System.lineSeparator()
                + System.lineSeparator() + "        ProxyDataSource proxyDataSource = QuickPerfSqlDataSourceBuilder.aDataSourceBuilder()"
                + System.lineSeparator() + "                                          .buildProxy(dataSource);"
                + System.lineSeparator() + "\t\t// Use ProxyDatasource in the test";
    }

}
