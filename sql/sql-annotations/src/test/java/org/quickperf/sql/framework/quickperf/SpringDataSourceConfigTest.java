/*
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 *
 * Copyright 2019-2022 the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.junit.Test;
import org.quickperf.sql.framework.ClassPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.quickperf.sql.framework.quickperf.QuickPerfDependency.QUICKPERF_SPRING_BOOT_1_SQL_STARTER;
import static org.quickperf.sql.framework.quickperf.QuickPerfDependency.QUICKPERF_SPRING_BOOT_2_SQL_STARTER;
import static org.quickperf.sql.framework.quickperf.QuickPerfDependency.QUICKPERF_SQL_SPRING_4;
import static org.quickperf.sql.framework.quickperf.QuickPerfDependency.QUICKPERF_SQL_SPRING_5;

public class SpringDataSourceConfigTest {

    @Test public void
    should_suggest_the_spring_boot_1_starter_if_it_is_not_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot1()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SPRING_BOOT_1_SQL_STARTER.getArtifactId());

    }

    @Test public void
    should_not_suggest_the_spring_boot_1_starter_if_it_is_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot1()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SPRING_BOOT_1_SQL_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).doesNotContain(QUICKPERF_SPRING_BOOT_1_SQL_STARTER.getArtifactId());

    }

    @Test public void
    should_suggest_the_spring_boot_2_starter_if_it_is_not_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot3()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId());

    }

    @Test public void
    should_not_suggest_the_spring_boot_2_starter_if_it_is_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot2()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).doesNotContain(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId());

    }

    // The class path of Spring Boot 4 also contains Spring 7
    @Test public void
    should_suggest_the_spring_boot_2_starter_with_spring_boot_4_if_it_is_not_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot4()).thenReturn(true);
        when(classPath.containsSpring7()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_5.getArtifactId());

    }

    @Test public void
    should_suggest_nothing_with_spring_boot_4_if_the_spring_boot_2_starter_is_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot4()).thenReturn(true);
        when(classPath.containsSpring7()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).isEmpty();

    }

    @Test public void
    should_suggest_quick_perf_sql_spring5_with_spring_7_without_spring_boot() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpring7()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SQL_SPRING_5.getArtifactId())
                           .contains("QuickPerfSqlConfig");

    }

    @Test public void
    should_suggest_quick_perf_sql_spring5_with_spring_6_without_spring_boot() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpring6()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SQL_SPRING_5.getArtifactId())
                           .contains("QuickPerfSqlConfig");

    }

    // Without Spring Boot, the Spring TestContext Framework ignores @Import on a test class
    @Test public void
    should_suggest_adding_quick_perf_sql_config_to_the_configuration_classes_of_the_test_without_spring_boot() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpring7()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SQL_SPRING_5)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("Add QuickPerfSqlConfig to the configuration classes of the test")
                           .contains("@ContextConfiguration(classes = {YourConfig.class, QuickPerfSqlConfig.class})")
                           .contains("Without Spring Boot, @Import on the test class has no effect")
                           .doesNotContain("\t@Import(QuickPerfSqlConfig.class)")
                           .doesNotContain("add the following dependency");

    }

    @Test public void
    should_suggest_quick_perf_sql_spring4_then_adding_quick_perf_sql_config_to_the_configuration_classes_with_spring_4() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpring4()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SQL_SPRING_4.getArtifactId())
                           .contains("Then add QuickPerfSqlConfig to the configuration classes of the test")
                           .contains("@ContextConfiguration(classes = {YourConfig.class, QuickPerfSqlConfig.class})")
                           .contains("Without Spring Boot, @Import on the test class has no effect")
                           .doesNotContain("\t@Import(QuickPerfSqlConfig.class)");

    }

    // Gradle 7 removed the testCompile configuration. The single-string notation works with the Groovy and Kotlin DSLs,
    // and Gradle 9.1 deprecated the named-argument one
    @Test public void
    should_suggest_a_gradle_dependency_in_the_test_implementation_configuration() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot3()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("testImplementation(\"org.quickperf:quick-perf-springboot2-sql-starter\")")
                           .doesNotContain("testCompile");

    }

}
