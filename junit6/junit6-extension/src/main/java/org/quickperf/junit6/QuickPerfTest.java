/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit6;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers {@link QuickPerfTestExtension}, the QuickPerf extension for JUnit 6. Declare it before the other extension
 * annotations, such as {@code @SpringBootTest} or {@code @DataJpaTest}, so that QuickPerf is registered first. It also
 * works on a superclass and inside a composed annotation.
 */
@ExtendWith(QuickPerfTestExtension.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@Documented
public @interface QuickPerfTest {

}
