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
 * The Spring Boot 4 side of the tests of spring/spring-boot-shared-test-sources, which this module compiles against
 * Spring Boot 4. junit5-spring-boot-3-test compiles them against Spring Boot 3, with its own class of this name. The
 * shared tests declare these annotations, qualified (for example <code>@SpringBootGeneration.JdbcTest</code>), instead
 * of the QuickPerf extension and of the annotations that Spring Boot 4 moved to other packages.
 * SpringBootGenerationTest checks them.
 */
public final class SpringBootGeneration {

    private SpringBootGeneration() {
    }

    /**
     * Registers quick-perf-junit6. The shared tests that declare org.quickperf.junit5.QuickPerfTest register
     * quick-perf-junit5, which the Spring Boot 3 users who upgrade keep.
     */
    @org.quickperf.junit6.QuickPerfTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface QuickPerfTest {
    }

    @org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface DataJpaTest {
    }

    @org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface DataJdbcTest {
    }

    @org.springframework.boot.jdbc.test.autoconfigure.JdbcTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface JdbcTest {
    }

    @org.springframework.boot.jooq.test.autoconfigure.JooqTest
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface JooqTest {
    }

    @org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    public @interface AutoConfigureMockMvc {
    }

}
