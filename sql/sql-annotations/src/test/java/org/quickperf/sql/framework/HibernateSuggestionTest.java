/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class HibernateSuggestionTest {

    @Test public void
    should_suggest_an_entity_graph_with_spring_data_jpa() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringDataJpa()).thenReturn(true);

        // WHEN
        String suggestion = HibernateSuggestion.nPlusOneSelectSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).contains("With Spring Data JPA, you may fix it by adding @EntityGraph")
                              .doesNotContain("Quarkus");

    }

    @Test public void
    should_suggest_nothing_more_than_the_hibernate_solutions_without_spring_data_jpa_and_quarkus() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);

        // WHEN
        String suggestion = HibernateSuggestion.nPlusOneSelectSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).isEmpty();

    }

    @Test public void
    should_suggest_the_join_fetch_of_quarkus_and_no_entity_graph_with_the_spring_data_jpa_extension_of_quarkus() {

        // GIVEN
        String value = "/repository/io/quarkus/quarkus-core/3.8.6.1/quarkus-core-3.8.6.1.jar"
                     + ";/repository/io/quarkus/quarkus-spring-data-jpa-api/2.1.SP2/quarkus-spring-data-jpa-api-2.1.SP2.jar";
        ClassPath classPath = new ClassPath(value, getClass().getClassLoader());

        // WHEN
        String suggestion = HibernateSuggestion.nPlusOneSelectSuggestionFor(classPath);

        // THEN
        assertThat(classPath.containsSpringDataJpa()).isTrue();
        assertThat(suggestion).contains("With Quarkus, you can write the JOIN FETCH in a Panache query")
                              .contains("@Query of a Spring Data JPA repository")
                              .doesNotContain("@EntityGraph");

    }

    @Test public void
    should_suggest_the_join_fetch_of_quarkus_without_spring_data_jpa() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);

        // WHEN
        String suggestion = HibernateSuggestion.nPlusOneSelectSuggestionFor(classPath);

        // THEN
        assertThat(suggestion).contains("With Quarkus, you can write the JOIN FETCH in a Panache query");

    }

}
