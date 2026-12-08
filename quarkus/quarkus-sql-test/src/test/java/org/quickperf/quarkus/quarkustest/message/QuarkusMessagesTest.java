/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.message;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.quickperf.QuickPerfSqlQuarkus;

import static org.assertj.core.api.Assertions.assertThat;

// The messages of QuickPerf adapt to the frameworks it detects. Under continuous testing (mvn quarkus:test), the class
// path of the JVM is a single jar, the launcher of Quarkus: QuickPerf then detects the frameworks with the class loaders,
// which continuous-testing.sh checks in the failure messages it logs
@DisableQuickPerf
public class QuarkusMessagesTest {

    private static final String LINE_SEPARATOR = System.lineSeparator();

    @QuarkusTest
    public static class MessagesUnderQuarkus {

        @ExpectSelect(1)
        @Test
        public void execute_no_sql_statement_expecting_one_select() {
        }

        // The context class loader is a class loader of Quarkus, which sees the dependencies of the application
        @Test
        public void detect_quarkus_hibernate_orm_and_the_quickperf_extension() throws ClassNotFoundException {
            assertThat(ClassPath.INSTANCE.containsQuarkusCore()).isTrue();
            assertThat(ClassPath.INSTANCE.containsHibernate()).isTrue();
            assertThat(ClassPath.INSTANCE.containsQuickPerfSqlQuarkus()).isTrue();
            // The class the detection looks for when the class path does not name the jar of the extension
            Class.forName(QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS, false
                        , Thread.currentThread().getContextClassLoader());
        }

    }

    @Test
    public void should_name_the_remaining_causes_if_a_test_using_the_quickperf_extension_executes_no_sql_statement() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(MessagesUnderQuarkus.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        String failure = result.getFailureOf("execute_no_sql_statement_expecting_one_select");
        assertThat(failure)
                .contains("[PERF] You may think that <1> select statement was sent to the database" + LINE_SEPARATOR
                        + "       But there is in fact <0>...")
                .contains("[JDBC QUERY EXECUTION (executeQuery, executeBatch, ...)]" + LINE_SEPARATOR
                        + LINE_SEPARATOR
                        + "No SQL execution is detected." + LINE_SEPARATOR
                        + "QuickPerf uses a proxy on the data source to intercept the SQL executions." + LINE_SEPARATOR
                        + LINE_SEPARATOR
                        + "quick-perf-sql-quarkus proxies the JDBC connections of the Quarkus data sources, in the JVM"
                        + " of the test. QuickPerf records no SQL execution:" + LINE_SEPARATOR
                        + "\t* In a @QuarkusIntegrationTest, which tests the packaged application, native or not: the"
                        + " application runs in another process." + LINE_SEPARATOR
                        + "\t  An integration test class extending a @QuarkusTest class inherits the QuickPerf"
                        + " annotations of its test methods: skip these tests in the integration test class, for"
                        + " example with @DisabledOnIntegrationTest, or disable QuickPerf in the JVM of the integration"
                        + " tests only, with the disableQuickPerf=true system property in their configuration, such as"
                        + " the systemPropertyVariables of maven-failsafe-plugin. -DdisableQuickPerf=true on the mvn"
                        + " command line would also disable QuickPerf in the @QuarkusTest tests."
                        + " See https://github.com/quick-perf/doc/wiki/Quarkus#known-limitations" + LINE_SEPARATOR
                        + "\t* With a reactive data source (reactive SQL clients, Hibernate Reactive): it does not use"
                        + " JDBC." + LINE_SEPARATOR
                        + "\t* With a connection that does not come from an Agroal pool, the pool behind the JDBC data"
                        + " sources of Quarkus: from DriverManager, or from a pool of another library.")
                // Neither the advice given without the extension, nor the one given without a known framework
                .doesNotContain("add the following dependency")
                .doesNotContain("<artifactId>quick-perf-sql-quarkus</artifactId>")
                .doesNotContain("QuickPerfSqlDataSourceBuilder");

    }

    @Test
    public void should_detect_quarkus_hibernate_orm_and_the_quickperf_extension_in_a_quarkus_test() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(MessagesUnderQuarkus.class);

        // THEN
        assertThat(result.isSuccessful("detect_quarkus_hibernate_orm_and_the_quickperf_extension"))
                .as(result.toString()).isTrue();

    }

}
