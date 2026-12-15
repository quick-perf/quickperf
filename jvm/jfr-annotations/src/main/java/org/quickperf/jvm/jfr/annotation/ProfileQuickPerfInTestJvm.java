/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>ProfileQuickPerfInTestJvm</code> annotation profiles with <code>JDK Flight Recorder (JFR)</code> the
 * specific JVM in which the test is executed, QuickPerf code included. This JVM starts a JFR recording with the
 * <code>profile</code> settings at startup and dumps it to a <code>dumponexit.jfr</code> file of the current working
 * directory when it exits.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ProfileQuickPerfInTestJvm {
}
