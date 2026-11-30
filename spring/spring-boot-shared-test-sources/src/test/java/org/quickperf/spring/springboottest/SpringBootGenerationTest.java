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
package org.quickperf.spring.springboottest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.platform.commons.annotation.Testable;
import org.junit.platform.commons.support.AnnotationSupport;
import org.junit.platform.commons.support.HierarchyTraversalMode;
import org.junit.platform.commons.support.ReflectionSupport;
import org.quickperf.spring.springboottest.datajpatest.DetectionOfNPlusOneSelectWithDataJpa;
import org.quickperf.spring.springboottest.mockmvc.DetectionOfNPlusOneSelectWithMockMvc;
import org.quickperf.spring.springboottest.service.DetectionOfNPlusOneSelectInServiceWithExpectMaxSelect;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;

// The compiler checks that the annotations of SpringBootGeneration exist, not what they stand for, and a test class
// that lost its QuickPerf extension or its test slice can still pass. These tests check the annotations of the
// SpringBootGeneration class of the module, and how the test classes of the module register QuickPerf.
class SpringBootGenerationTest {

    private static final String QUICK_PERF_JUNIT5_EXTENSION = "org.quickperf.junit5.QuickPerfTestExtension";

    private static final String QUICK_PERF_JUNIT6_EXTENSION = "org.quickperf.junit6.QuickPerfTestExtension";

    @ParameterizedTest
    @ValueSource(classes = {
            SpringBootGeneration.DataJpaTest.class
          , SpringBootGeneration.DataJdbcTest.class
          , SpringBootGeneration.JdbcTest.class
          , SpringBootGeneration.JooqTest.class
          , SpringBootGeneration.AutoConfigureMockMvc.class
    })
    void should_stand_for_the_spring_boot_annotation_of_the_same_name(Class<? extends Annotation> annotation) {

        // WHEN
        List<String> springBootAnnotations = Arrays.stream(annotation.getAnnotations())
                .map(Annotation::annotationType)
                .filter(annotationType -> annotationType.getName().startsWith("org.springframework.boot."))
                .map(Class::getSimpleName)
                .collect(toList());

        // THEN
        assertThat(springBootAnnotations).containsExactly(annotation.getSimpleName());

    }

    @Test
    void should_register_the_quick_perf_extension_of_the_module() {

        // GIVEN
        // quick-perf-junit6 needs JUnit 6, so only junit6-spring-boot-4-test has it on its class path
        String extensionOfTheModule = isOnTheClassPath(QUICK_PERF_JUNIT6_EXTENSION) ? QUICK_PERF_JUNIT6_EXTENSION
                                                                                     : QUICK_PERF_JUNIT5_EXTENSION;

        // WHEN
        List<String> extensions = extensionsRegisteredBy(SpringBootGeneration.QuickPerfTest.class);

        // THEN
        assertThat(extensions).containsExactly(extensionOfTheModule);

    }

    // On Spring Boot 4, these test classes keep quick-perf-junit5, which the Spring Boot 3 users who upgrade keep
    @Test
    void should_declare_quick_perf_junit5_on_the_chosen_test_classes_only() {

        // WHEN
        List<Class<?>> testClassesDeclaringQuickPerfJUnit5 = testClassesWhere(
                testClass -> testClass.isAnnotationPresent(org.quickperf.junit5.QuickPerfTest.class));

        // THEN
        assertThat(testClassesDeclaringQuickPerfJUnit5).containsOnly(
                DetectionOfNPlusOneSelectWithDataJpa.class
              , DetectionOfNPlusOneSelectWithMockMvc.class
              , DetectionOfNPlusOneSelectInServiceWithExpectMaxSelect.class
              , SpringBootNewJvmJunit5Test.NPlusOneSelectInANewJvm.class
        );

    }

    // Each QuickPerf @QuickPerfTest asks to be declared before the other extension annotations
    @Test
    void should_register_one_quick_perf_extension_before_the_spring_extension() {

        // GIVEN
        String springExtension = SpringExtension.class.getName();
        List<Class<?>> springTestClasses = testClassesWhere(
                testClass -> extensionsRegisteredBy(testClass).contains(springExtension));

        // THEN
        assertThat(springTestClasses).isNotEmpty();
        for (Class<?> springTestClass : springTestClasses) {
            List<String> quickPerfAndSpringExtensions = extensionsRegisteredBy(springTestClass).stream()
                    .filter(extension -> extension.equals(QUICK_PERF_JUNIT5_EXTENSION)
                                      || extension.equals(QUICK_PERF_JUNIT6_EXTENSION)
                                      || extension.equals(springExtension))
                    .collect(toList());
            assertThat(quickPerfAndSpringExtensions).as(springTestClass.getName())
                                                     .hasSize(2)
                                                     .endsWith(springExtension);
        }

    }

    // The JUnit test classes of this package and its subpackages, nested classes included
    private static List<Class<?>> testClassesWhere(Predicate<Class<?>> condition) {
        Predicate<Class<?>> isTestClass = testClass -> !AnnotationSupport.findAnnotatedMethods(
                testClass, Testable.class, HierarchyTraversalMode.TOP_DOWN).isEmpty();
        return ReflectionSupport.findAllClassesInPackage(SpringBootGenerationTest.class.getPackage().getName()
                                                       , isTestClass.and(condition)
                                                       , className -> true);
    }

    // In the order of the registration by JUnit
    private static List<String> extensionsRegisteredBy(AnnotatedElement element) {
        return AnnotationSupport.findRepeatableAnnotations(element, ExtendWith.class).stream()
                .flatMap(extendWith -> Arrays.stream(extendWith.value()))
                .map(Class::getName)
                .collect(toList());
    }

    private static boolean isOnTheClassPath(String className) {
        try {
            Class.forName(className, false, SpringBootGenerationTest.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

}
