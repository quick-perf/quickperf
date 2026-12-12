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
 * The <code>DisableGlobalAnnotations</code> annotation disables QuickPerf annotations having a <u>global</u> scope.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;DisableGlobalAnnotations</b>
 *      <b>&#064;Test</b>
 *      public void execute() {
 *          <code>...</code>
 *      }
 * </pre>
 *
 * @see FunctionalIteration
 * @see DisableQuickPerf
 * @see org.quickperf.config.SpecifiableGlobalAnnotations
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisableGlobalAnnotations {

    /**
     * To comment on the reason why global annotations are disabled.
     * @return the reason why global annotations are disabled
     */
    String comment() default "";

}
