/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Registers {@link QuickPerfTestExtension}, the QuickPerf extension for JUnit 5, on the annotated test class, so that
 * QuickPerf executes the QuickPerf annotations of its tests. It is the same as
 * {@code @ExtendWith(QuickPerfTestExtension.class)}. To register the extension for every test class without this
 * annotation, enable the automatic registration of extensions: see {@link QuickPerfTestExtension}.
 */
@ExtendWith(QuickPerfTestExtension.class)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface QuickPerfTest {

}
