/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

public class MemoryDatabaseHibernateDialect {

    public static final MemoryDatabaseHibernateDialect INSTANCE = new MemoryDatabaseHibernateDialect();

    private MemoryDatabaseHibernateDialect() { }

    public String getHibernateDialect() {
        return "org.hibernate.dialect.H2Dialect";
    }

}
