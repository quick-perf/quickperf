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
import static org.quickperf.sql.framework.quickperf.QuickPerfDependency.QUICKPERF_SQL_SPRING_BOOT_STARTER;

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

    // The class path of Spring Boot 2 also contains Spring 5
    @Test public void
    should_suggest_the_spring_boot_2_starter_if_it_is_not_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot2()).thenReturn(true);
        when(classPath.containsSpring5()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_BOOT_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_5.getArtifactId());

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

    // On a Spring Boot 2 class path, the jar of a library such as jasypt-spring-boot-3.0.4.jar matches spring-boot-3
    @Test public void
    should_suggest_the_spring_boot_2_starter_if_a_jar_name_of_a_spring_boot_2_class_path_contains_spring_boot_3() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot2()).thenReturn(true);
        when(classPath.containsSpring5()).thenReturn(true);
        when(classPath.containsSpringBoot3()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_BOOT_STARTER.getArtifactId());

    }

    @Test public void
    should_suggest_nothing_with_the_spring_boot_2_starter_if_a_jar_name_of_a_spring_boot_2_class_path_contains_spring_boot_4() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot2()).thenReturn(true);
        when(classPath.containsSpring5()).thenReturn(true);
        when(classPath.containsSpringBoot4()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).isEmpty();

    }

    // The advice tests Spring Boot 3 and 4 before Spring Boot 2
    @Test public void
    should_suggest_the_spring_boot_starter_if_a_jar_name_of_a_spring_boot_3_class_path_contains_spring_boot_2() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot3()).thenReturn(true);
        when(classPath.containsSpring6()).thenReturn(true);
        when(classPath.containsSpringBoot2()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SQL_SPRING_BOOT_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId());

    }

    // The class path of Spring Boot 3 also contains Spring 6
    @Test public void
    should_suggest_the_spring_boot_starter_with_spring_boot_3_if_it_is_not_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot3()).thenReturn(true);
        when(classPath.containsSpring6()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SQL_SPRING_BOOT_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_5.getArtifactId());

    }

    @Test public void
    should_suggest_nothing_with_spring_boot_3_if_the_spring_boot_starter_is_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot3()).thenReturn(true);
        when(classPath.containsSpring6()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SQL_SPRING_BOOT_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).isEmpty();

    }

    // Spring Boot 3 ignores the auto-configurations of spring.factories: the Spring Boot 2 starter registers nothing
    @Test public void
    should_suggest_replacing_the_spring_boot_2_starter_with_spring_boot_3() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot3()).thenReturn(true);
        when(classPath.containsSpring6()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId() + " supports Spring Boot 2 only")
                           .contains("Replace it with")
                           .contains(QUICKPERF_SQL_SPRING_BOOT_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_5.getArtifactId());

    }

    // The class path of Spring Boot 4 also contains Spring 7
    @Test public void
    should_suggest_the_spring_boot_starter_with_spring_boot_4_if_it_is_not_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot4()).thenReturn(true);
        when(classPath.containsSpring7()).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains("add the following dependency")
                           .contains(QUICKPERF_SQL_SPRING_BOOT_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_5.getArtifactId());

    }

    @Test public void
    should_suggest_nothing_with_spring_boot_4_if_the_spring_boot_starter_is_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot4()).thenReturn(true);
        when(classPath.containsSpring7()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SQL_SPRING_BOOT_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).isEmpty();

    }

    @Test public void
    should_suggest_replacing_the_spring_boot_2_starter_with_spring_boot_4() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot4()).thenReturn(true);
        when(classPath.containsSpring7()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)).thenReturn(true);

        // WHEN
        String message = new SpringDataSourceConfig(classPath).getMessage();

        // THEN
        assertThat(message).contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId() + " supports Spring Boot 2 only")
                           .contains("Replace it with")
                           .contains(QUICKPERF_SQL_SPRING_BOOT_STARTER.getArtifactId())
                           .doesNotContain(QUICKPERF_SQL_SPRING_5.getArtifactId());

    }

    // The Spring Boot 2 starter registers nothing on Spring Boot 4, and the other one configures the proxy
    @Test public void
    should_suggest_nothing_with_spring_boot_4_if_both_starters_are_on_the_class_path() {

        // GIVEN
        ClassPath classPath = mock(ClassPath.class);
        when(classPath.containsSpringBoot4()).thenReturn(true);
        when(classPath.containsSpring7()).thenReturn(true);
        when(classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)).thenReturn(true);
        when(classPath.contains(QUICKPERF_SQL_SPRING_BOOT_STARTER)).thenReturn(true);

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
        assertThat(message).contains("testImplementation(\"org.quickperf:quick-perf-sql-spring-boot-starter\")")
                           .doesNotContain("testCompile");

    }

}
