/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework;

import org.quickperf.SystemProperties;

public enum JdbcSuggestion implements QuickPerfSuggestion {

    SERVER_ROUND_TRIPS {
        @Override
        public String getMessage() {
            String bomb = "\uD83D\uDCA3";
            return    bomb + " " + "You may have even more select statements with production data."
                    + System.lineSeparator()
                    + "Be careful with the cost of JDBC roundtrips: "
                    + "https://blog.jooq.org/2017/12/18/the-cost-of-jdbc-server-roundtrips/";
        }
    },

    BATCHING {
        @Override
        public String getMessage() {
            if(SystemProperties.SIMPLIFIED_SQL_DISPLAY.evaluate()) {
                return "";
            }
            if (  ClassPath.INSTANCE.containsSpringDataJpa()
               && ClassPath.INSTANCE.containsSpringBoot() ) {
                return SpringDataJpaSpringBootSuggestion.BATCHING.getMessage();
            }
            if (ClassPath.INSTANCE.containsHibernate()) {
                return HibernateSuggestion.BATCHING.getMessage();
            }
            return "";
        }
    }

}
