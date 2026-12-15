/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>JvmOptions</code> annotation makes the test executed in a specific JVM having the given JVM options.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;JvmOptions("-Xlog:gc*")</b>
 *      public void execute() {
 *          <code>...</code>
 *      }
 * </pre>
 *
 * @see <a href="https://chriswhocodes.com/vm-options-explorer.html">This</a> tool developed by Chris Newland can be
 * used to explore the available JVM options.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface JvmOptions {

    /**
     * JVM arguments.
     *
     * @return the JVM arguments
     */
    String value() default "";

}
