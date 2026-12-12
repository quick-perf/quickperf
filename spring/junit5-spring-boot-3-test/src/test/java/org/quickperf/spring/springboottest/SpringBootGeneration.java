/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The Spring Boot 3 side of the tests of spring/spring-boot-shared-test-sources, which this module compiles against
 * Spring Boot 3. junit6-spring-boot-4-test compiles them against Spring Boot 4, with its own class of this name. The
 * shared tests declare these annotations, qualified (for example <code>@SpringBootGeneration.JdbcTest</code>), instead
 * of the QuickPerf extension and of the annotations that Spring Boot 4 moved to other packages.
 * SpringBootGenerationTest checks them.
 */
public final class SpringBootGeneration {

    private SpringBootGeneration() {
    }

    /**
     * Registers quick-perf-junit5: quick-perf-junit6 needs JUnit 6, and Spring Boot 3 manages JUnit 5.
     */
    @org.quickperf.junit5.QuickPerfTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface QuickPerfTest {
    }

    @org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface DataJpaTest {
    }

    @org.springframework.boot.test.autoconfigure.data.jdbc.DataJdbcTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface DataJdbcTest {
    }

    @org.springframework.boot.test.autoconfigure.jdbc.JdbcTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface JdbcTest {
    }

    @org.springframework.boot.test.autoconfigure.jooq.JooqTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface JooqTest {
    }

    @org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface AutoConfigureMockMvc {
    }

}
