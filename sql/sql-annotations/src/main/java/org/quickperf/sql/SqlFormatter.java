/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

public interface SqlFormatter {

    SqlFormatter NONE = new SqlFormatter() {
        @Override
        public String formatQuery(String query) {
            return query;
        }
    };

    String formatQuery(String query);

}
