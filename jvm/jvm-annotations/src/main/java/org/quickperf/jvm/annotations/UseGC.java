/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.annotations;

import org.quickperf.jvm.gc.GC;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>UseGC</code> annotation makes the test executed in a specific JVM with the given Garbage Collector (GC).<p>
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;UseGC(GC.EPSILON_GC)</b>
 *      public void execute() {
 *          <code>...</code>
 *      }
 * </pre>
 *
 * @see org.quickperf.jvm.gc.GC
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface UseGC {

    /**
     * Garbage Collector type.
     *
     * @return the Garbage Collector type
     */
    GC value() default GC.DEFAULT;

}
