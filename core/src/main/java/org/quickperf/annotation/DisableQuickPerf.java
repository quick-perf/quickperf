/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>DisableQuickPerf</code> annotation disables all QuickPerf annotations on every scope (test, method, global).
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;DisableQuickPerf</b>
 *      <b>&#064;ExpectNoNPlusOneSelects</b>
 *      public void execute() {
 *          <code>...</code>
 *      }
 * </pre>
 *
 * @see FunctionalIteration
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisableQuickPerf {

    /**
     * To comment on the reason why QuickPerf annotations are disabled.
     * @return the reason why QuickPerf annotations are disabled
     */
    String comment() default "";

}
