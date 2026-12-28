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
 * Cancels behavior of {@link ExpectAllConnectionsUsed}, for a test whose unused connections are accepted. For example,
 * the tested code begins a transaction, then refuses a value before any SQL statement.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;AllowUnusedConnections(comment = "The title is checked in the transaction")</b>
 *      public void should_refuse_an_empty_title() {
 *          <code>..</code>
 *      }
 * </pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface AllowUnusedConnections {

    /**
     * To comment on the reason why unused connections are allowed.
     * @return the reason why unused connections are allowed
     */
    String comment() default "";

}
