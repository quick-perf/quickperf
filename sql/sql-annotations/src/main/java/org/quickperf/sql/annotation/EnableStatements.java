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
 * Cancels behavior of {@link DisableStatements}.
 *
 * @deprecated Use {@link AllowStatements} instead.
 */
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface EnableStatements {

    /**
     * To comment on the reason why {@link java.sql.Statement} is enabled.
     * @return the reason why {@link java.sql.Statement} is enabled.
     */
    String comment() default "";

}
