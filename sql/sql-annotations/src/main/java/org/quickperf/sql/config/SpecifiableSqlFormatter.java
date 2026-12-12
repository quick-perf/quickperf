/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

import org.quickperf.sql.SqlFormatter;

public interface SpecifiableSqlFormatter {

    SqlFormatter specifySqlFormatter();

}
