/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import java.util.Collection;

/**
 * The tables ignored by the detection of the N+1 selects and by the check of JDBC batching: the ones of the Spring Batch
 * metadata, and the ones given by the user.
 */
public class IgnoredTables {

    // Spring Batch saves the progress of each job in these tables, one statement at a time. It also repeats their SELECTs
    // with different parameter values for each step, partition or launch of a job: they are not N+1 selects.
    private static final String[] SPRING_BATCH_METADATA_TABLES = {
            "BATCH_JOB_INSTANCE"
          , "BATCH_JOB_EXECUTION"
          , "BATCH_JOB_EXECUTION_PARAMS"
          , "BATCH_JOB_EXECUTION_CONTEXT"
          , "BATCH_STEP_EXECUTION"
          , "BATCH_STEP_EXECUTION_CONTEXT"
          // The next ids, for a database such as MySQL. Spring Batch 6 renamed the first one to the second one.
          , "BATCH_JOB_SEQ"
          , "BATCH_JOB_INSTANCE_SEQ"
          , "BATCH_JOB_EXECUTION_SEQ"
          , "BATCH_STEP_EXECUTION_SEQ"
    };

    private final String[] tablesOfUser;

    public IgnoredTables(String... tablesOfUser) {
        this.tablesOfUser = tablesOfUser;
    }

    /** @return false without any table */
    public boolean containAll(Collection<String> tables) {
        for (String table : tables) {
            if (!contain(table)) {
                return false;
            }
        }
        return !tables.isEmpty();
    }

    /** @param table the name without quotes, and with the schema if the statement gives it: my_schema.my_table */
    public boolean contain(String table) {
        for (String springBatchTable : SPRING_BATCH_METADATA_TABLES) {
            // The prefix of the tables can be configured: MY_APP_BATCH_JOB_INSTANCE
            if (endsWith(springBatchTable, table)) {
                return true;
            }
        }
        for (String tableOfUser : tablesOfUser) {
            // The schema is optional: SETTINGS is also MY_SCHEMA.SETTINGS
            if (tableOfUser.equalsIgnoreCase(table) || endsWith("." + tableOfUser, table)) {
                return true;
            }
        }
        return false;
    }

    private static boolean endsWith(String end, String table) {
        boolean ignoreCase = true;
        return table.regionMatches(ignoreCase, table.length() - end.length(), end, 0, end.length());
    }

}
