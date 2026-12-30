/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.library;

import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The application of the JDBC batching scenarios. It is not in the package of FootballApplication, so that this one does
 * not find its entities, repositories and services.
 */
@SpringBootApplication
public class LibraryApplication {

    /** A new database for each application context: a context does not drop the tables of another one. */
    public static final String OWN_DATABASE = "spring.datasource.url=jdbc:h2:mem:${random.uuid};DB_CLOSE_DELAY=-1";

    /** Without the import.sql file of FootballApplication, whose tables do not exist here. */
    public static final String NO_IMPORT_SQL = "spring.jpa.properties.hibernate.hbm2ddl.import_files=no-import.sql";

    public static final String BATCH_SIZE_OF_30 = "spring.jpa.properties.hibernate.jdbc.batch_size=30";

    public static final String ORDER_INSERTS = "spring.jpa.properties.hibernate.order_inserts=true";

}
