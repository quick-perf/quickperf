/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * The tables ignored by the detection of the N+1 selects: the ones of the Spring Batch metadata, and the ones given by
 * the user.
 */
class IgnoredTables {

    // Spring Batch repeats the SELECTs of these tables with different parameter values for each step, partition or
    // launch of a job: they are not N+1 selects.
    private static final List<String> SPRING_BATCH_METADATA_TABLES = Arrays.asList(
            "BATCH_JOB_INSTANCE"
          , "BATCH_JOB_EXECUTION"
          , "BATCH_JOB_EXECUTION_PARAMS"
          , "BATCH_JOB_EXECUTION_CONTEXT"
          , "BATCH_STEP_EXECUTION"
          , "BATCH_STEP_EXECUTION_CONTEXT"
    );

    private final List<String> tablesOfUser = new ArrayList<>();

    IgnoredTables(String... tablesOfUser) {
        for (String table : tablesOfUser) {
            this.tablesOfUser.add(table.toUpperCase(Locale.ROOT));
        }
    }

    /**
     * A SELECT that also reads another table is not ignored: it can be an N+1 select on this other table.
     */
    boolean containAllTablesOf(String select) {
        Collection<String> tables = SelectedTables.of(select);
        for (String table : tables) {
            if (!contain(table.toUpperCase(Locale.ROOT))) {
                return false;
            }
        }
        return !tables.isEmpty();
    }

    private boolean contain(String table) {
        for (String springBatchTable : SPRING_BATCH_METADATA_TABLES) {
            // The prefix of the tables can be configured: MY_APP_BATCH_JOB_INSTANCE
            if (table.endsWith(springBatchTable)) {
                return true;
            }
        }
        for (String tableOfUser : tablesOfUser) {
            // The schema is optional: SETTINGS is also MY_SCHEMA.SETTINGS
            if (table.equals(tableOfUser) || table.endsWith("." + tableOfUser)) {
                return true;
            }
        }
        return false;
    }

}
