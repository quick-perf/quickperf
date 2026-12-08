/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.QuickPerfSuggestion;

import static org.quickperf.sql.framework.quickperf.QuickPerfDependency.QUICKPERF_SQL_QUARKUS;

class QuarkusDataSourceConfig implements QuickPerfSuggestion {

    private static final String LINE_SEPARATOR = System.lineSeparator();

    private final ClassPath classPath;

    QuarkusDataSourceConfig(ClassPath classPath) {
        this.classPath = classPath;
    }

    @Override
    public String getMessage() {

        // The extension is compiled for Java 17 against Quarkus 3.8: the dependency would break an older build
        if (!classPath.containsQuickPerfSqlQuarkus()) {
            return    "To configure it, add the following dependency: "
                    + LINE_SEPARATOR + QUICKPERF_SQL_QUARKUS.formatForBuildTools()
                    + LINE_SEPARATOR + QUICKPERF_SQL_QUARKUS.getArtifactId()
                    + " requires Quarkus 3.8 or later and Java 17 or later."
                    + " The supported versions are listed on https://github.com/quick-perf/doc/wiki/Quarkus";
        }

        // The extension proxies the connections handed out by the Agroal pools of the application, in test mode only
        return    QUICKPERF_SQL_QUARKUS.getArtifactId() + " proxies the JDBC connections of the Quarkus data sources,"
                + " in the JVM of the test. QuickPerf records no SQL execution:"
                + LINE_SEPARATOR + "\t* In a @QuarkusIntegrationTest, which tests the packaged application, native or not:"
                + " the application runs in another process."
                + LINE_SEPARATOR + "\t  An integration test class extending a @QuarkusTest class inherits the QuickPerf"
                + " annotations of its test methods: skip these tests in the integration test class, for example with"
                + " @DisabledOnIntegrationTest, or disable QuickPerf in the JVM of the integration tests only, with the"
                + " disableQuickPerf=true system property in their configuration, such as the systemPropertyVariables"
                + " of maven-failsafe-plugin. -DdisableQuickPerf=true on the mvn command line would also disable"
                + " QuickPerf in the @QuarkusTest tests."
                + " See https://github.com/quick-perf/doc/wiki/Quarkus#known-limitations"
                + LINE_SEPARATOR + "\t* With a reactive data source (reactive SQL clients, Hibernate Reactive): it does not"
                + " use JDBC."
                + LINE_SEPARATOR + "\t* With a connection that does not come from an Agroal pool, the pool behind the JDBC"
                + " data sources of Quarkus: from DriverManager, or from a pool of another library.";

    }

}
