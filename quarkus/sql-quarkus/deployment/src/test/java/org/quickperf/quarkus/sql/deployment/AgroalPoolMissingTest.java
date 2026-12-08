/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import io.quarkus.test.QuarkusUnitTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;

// A Quarkus version whose Agroal extension would not have the pool class that QuickPerf proxies
public class AgroalPoolMissingTest {

    @RegisterExtension
    static final QuarkusUnitTest TEST = new QuarkusUnitTest()
            .withEmptyApplication()
            .overrideConfigKey("quarkus.datasource.db-kind", "h2")
            .overrideConfigKey("quarkus.datasource.jdbc.url", "jdbc:h2:mem:quickperf;DB_CLOSE_DELAY=-1")
            .overrideConfigKey("quarkus.class-loading.removed-resources.\"io.agroal:agroal-pool\""
                             , "io/agroal/pool/DataSource.class")
            .assertException(throwable -> assertThat(rootMessageOf(throwable))
                    .contains("quick-perf-sql-quarkus cannot record the SQL statements of this application")
                    .contains("has the Agroal extension (JDBC data sources) but not the class io.agroal.pool.DataSource"));

    @Test
    public void should_fail_the_build_when_the_agroal_pool_class_is_missing() {
        fail("The build should have failed");
    }

    private static String rootMessageOf(Throwable throwable) {
        StringBuilder messages = new StringBuilder();
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            messages.append(cause.getMessage()).append(System.lineSeparator());
        }
        return messages.toString();
    }

}
