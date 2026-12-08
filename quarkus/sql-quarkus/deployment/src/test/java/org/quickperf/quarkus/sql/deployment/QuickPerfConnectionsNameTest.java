/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import org.junit.jupiter.api.Test;
import org.quickperf.quarkus.sql.QuickPerfConnections;
import org.quickperf.sql.framework.quickperf.QuickPerfSqlQuarkus;

import static org.assertj.core.api.Assertions.assertThat;

// Two strings name QuickPerfConnections and must follow a rename or a move of the class. This module sees the class and
// both strings.
public class QuickPerfConnectionsNameTest {

    // The method calls added to the Agroal pool by the bytecode transformation
    @Test
    public void should_call_quick_perf_connections_from_the_transformed_agroal_pool() {
        assertThat(AgroalPoolVisitor.QUICK_PERF_CONNECTIONS)
                .isEqualTo(QuickPerfConnections.class.getName().replace('.', '/'));
    }

    // quick-perf-sql-annotations does not depend on quick-perf-sql-quarkus, so it names this class with a string. No
    // other test compares them: under Surefire, ClassPath finds the jar of quick-perf-sql-quarkus before looking up
    // the class.
    @Test
    public void should_name_quick_perf_connections_in_quick_perf_sql_annotations() {
        assertThat(QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS).isEqualTo(QuickPerfConnections.class.getName());
    }

}
