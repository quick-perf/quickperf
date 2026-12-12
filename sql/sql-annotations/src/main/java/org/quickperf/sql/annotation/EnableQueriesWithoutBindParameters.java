/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Cancels behavior of {@link DisableQueriesWithoutBindParameters}.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;EnableQueriesWithoutBindParameters(comment = "Skewed data")</b>
 *      <b>&#064;Test</b>
 *      public void execute() {
 *          <code>...</code>
 *      }
 * </pre>
 *
 * @see <a href="https://medium.com/@FranckPachot/postgresql-bind-variable-peeking-fb4be4942252"><i>PostgreSQL
 * “bind variable peeking”</i></a>
 *
 * @deprecated Use {@link AllowInlinedParameters} instead.
 */
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface EnableQueriesWithoutBindParameters {

    /**
     * To comment on the reason why SQL queries without bind parameters are enabled.
     * @return the reason why SQL queries without bind parameters are enabled
     */
    String comment() default "";

}
