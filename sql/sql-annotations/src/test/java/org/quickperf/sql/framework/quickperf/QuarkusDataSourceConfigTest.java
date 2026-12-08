/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.junit.Test;
import org.quickperf.sql.framework.ClassPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class QuarkusDataSourceConfigTest {

    @Test public void
    should_suggest_quick_perf_sql_quarkus_if_it_is_not_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);

        // WHEN
        String message = new QuarkusDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("To configure it, add the following dependency")
                           .contains("\t\t\t<groupId>org.quickperf</groupId>")
                           .contains("\t\t\t<artifactId>quick-perf-sql-quarkus</artifactId>")
                           .contains("\t\t\t<scope>test</scope>")
                           .contains("testImplementation(\"org.quickperf:quick-perf-sql-quarkus\")")
                           .contains("https://search.maven.org/search?q=a:quick-perf-sql-quarkus")
                           .contains("quick-perf-sql-quarkus requires Quarkus 3.8 or later and Java 17 or later."
                                   + " The supported versions are listed on https://github.com/quick-perf/doc/wiki/Quarkus")
                           .doesNotContain("@QuarkusIntegrationTest")
                           .doesNotContain("quickperf-examples");

    }

    @Test public void
    should_name_the_cases_that_quick_perf_sql_quarkus_does_not_cover_if_it_is_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);
        when(classPath.containsQuickPerfSqlQuarkus()).thenReturn(true);

        // WHEN
        String message = new QuarkusDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("quick-perf-sql-quarkus proxies the JDBC connections of the Quarkus data sources")
                           .contains("\t* In a @QuarkusIntegrationTest, which tests the packaged application, native or"
                                   + " not: the application runs in another process.")
                           .contains("\t  An integration test class extending a @QuarkusTest class inherits the"
                                   + " QuickPerf annotations of its test methods: skip these tests in the integration"
                                   + " test class, for example with @DisabledOnIntegrationTest, or disable QuickPerf in"
                                   + " the JVM of the integration tests only, with the disableQuickPerf=true system"
                                   + " property in their configuration, such as the systemPropertyVariables of"
                                   + " maven-failsafe-plugin. -DdisableQuickPerf=true on the mvn command line would also"
                                   + " disable QuickPerf in the @QuarkusTest tests."
                                   + " See https://github.com/quick-perf/doc/wiki/Quarkus#known-limitations")
                           .contains("\t* With a reactive data source (reactive SQL clients, Hibernate Reactive): it"
                                   + " does not use JDBC.")
                           .contains("\t* With a connection that does not come from an Agroal pool")
                           .doesNotContain("add the following dependency")
                           .doesNotContain("<dependency>");

    }

}
