/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.junit.Test;
import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.QuickPerfSuggestion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DataSourceFrameworkConfigFactoryTest {

    @Test public void
    should_advise_on_quarkus_if_quarkus_is_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);

        // WHEN
        QuickPerfSuggestion suggestion = DataSourceFrameworkConfigFactory.makeFrom(classPath);

        // THEN
        assertThat(suggestion).isInstanceOf(QuarkusDataSourceConfig.class);

    }

    // A Quarkus application can also have Spring jars, from a library
    @Test public void
    should_advise_on_quarkus_rather_than_on_spring_if_both_are_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsQuarkusCore()).thenReturn(true);
        when(classPath.containsSpringCore()).thenReturn(true);

        // WHEN
        QuickPerfSuggestion suggestion = DataSourceFrameworkConfigFactory.makeFrom(classPath);

        // THEN
        assertThat(suggestion).isInstanceOf(QuarkusDataSourceConfig.class);

    }

    @Test public void
    should_advise_on_spring_if_spring_is_on_the_class_path_without_quarkus() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringCore()).thenReturn(true);

        // WHEN
        QuickPerfSuggestion suggestion = DataSourceFrameworkConfigFactory.makeFrom(classPath);

        // THEN
        assertThat(suggestion).isInstanceOf(SpringDataSourceConfig.class);

    }

}
