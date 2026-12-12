/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

public interface SqlExecutionPredicate {

    boolean test(SqlExecution sqlExecution);

}
