/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

public interface SqlQueryPredicate {

    boolean test(String sqlQuery);

}
