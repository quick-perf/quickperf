/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class JdbcSuggestionTest {

    @Test public void
    should_suggest_the_quarkus_property_of_the_batch_size_with_quarkus_and_hibernate() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);
        when(classPath.containsHibernate()).thenReturn(true);

        // WHEN
        String suggestion = JdbcSuggestion.batchingSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).contains("quarkus.hibernate-orm.jdbc.statement-batch-size")
                              .contains("quarkus.hibernate-orm.\"persistence-unit-name\".jdbc.statement-batch-size")
                              .contains("Note that IDENTITY generator disables JDBC batching")
                              .contains("quarkus.hibernate-orm.unsupported-properties.\"hibernate.order_inserts\"=true")
                              .contains("quarkus.hibernate-orm.\"persistence-unit-name\".unsupported-properties.\"hibernate.order_inserts\"=true")
                              .doesNotContain("hibernate.jdbc.batch_size")
                              .doesNotContain("spring.jpa");

    }

    // The Spring Data JPA extension of Quarkus brings quarkus-spring-data-jpa-api and quarkus-spring-boot-orm-api
    @Test public void
    should_suggest_the_quarkus_property_of_the_batch_size_with_the_spring_data_jpa_extension_of_quarkus() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);
        when(classPath.containsHibernate()).thenReturn(true);
        when(classPath.containsSpringDataJpa()).thenReturn(true);
        when(classPath.containsSpringBoot()).thenReturn(true);

        // WHEN
        String suggestion = JdbcSuggestion.batchingSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).contains("quarkus.hibernate-orm.jdbc.statement-batch-size")
                              .doesNotContain("spring.jpa");

    }

    @Test public void
    should_suggest_no_hibernate_property_with_quarkus_without_hibernate() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);

        // WHEN
        String suggestion = JdbcSuggestion.batchingSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).isEmpty();

    }

    @Test public void
    should_suggest_the_spring_boot_property_of_the_batch_size_with_spring_data_jpa_and_spring_boot() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsHibernate()).thenReturn(true);
        when(classPath.containsSpringDataJpa()).thenReturn(true);
        when(classPath.containsSpringBoot()).thenReturn(true);

        // WHEN
        String suggestion = JdbcSuggestion.batchingSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).contains("spring.jpa.properties.hibernate.jdbc.batch_size")
                              .doesNotContain("quarkus");

    }

    @Test public void
    should_suggest_the_hibernate_property_of_the_batch_size_with_hibernate() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsHibernate()).thenReturn(true);

        // WHEN
        String suggestion = JdbcSuggestion.batchingSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).contains("hibernate.jdbc.batch_size Hibernate property")
                              .doesNotContain("quarkus")
                              .doesNotContain("spring.jpa");

    }

}
