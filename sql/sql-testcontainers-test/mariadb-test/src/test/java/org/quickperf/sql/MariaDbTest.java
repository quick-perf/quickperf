/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;
import org.quickperf.junit5.QuickPerfTest;
import org.quickperf.sql.annotation.ExpectSelectedColumn;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;


public class MariaDbTest {

    @Testcontainers
    @QuickPerfTest
    public static class Select3ColumnsBut2Expected {

        @Container
        static final MariaDBContainer jdbcDatabaseContainer = new MariaDBContainer<>("mariadb:11.8.6")
                                                        .withDatabaseName("testcontainers")
                                                        .withUsername("nes")
                                                        .withPassword("quick");

        private final EntityManagerFactory entityManagerFactory = TcEntityManagerFactoryBuilder.build("org.hibernate.dialect.MariaDB103Dialect", jdbcDatabaseContainer);

        @ExpectSelectedColumn(2)
        @Test
        public void select_with_three_columns() {
            EntityManager entityManager = entityManagerFactory.createEntityManager();
            Query query = entityManager.createQuery("FROM " + Book.class.getCanonicalName());
            query.getResultList();
        }

    }

    @Test public void
    should_fail_if_the_number_of_selected_columns_is_not_this_expected() {

        // GIVEN
        Class<?> testClass = Select3ColumnsBut2Expected.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5Tests.JUnit5TestsResult testsResult = jUnit5Tests.run();

        // THEN
        assertThat(testsResult.getNumberOfFailures()).isOne();

        assertThat(testsResult.getErrorReport())
                .contains("You may think that <2> columns were selected")
                .contains("But in fact <3>...");

    }

}
