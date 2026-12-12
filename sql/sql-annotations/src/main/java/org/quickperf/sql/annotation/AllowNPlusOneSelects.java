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
 * Cancels behavior of {@link ExpectNoNPlusOneSelects}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface AllowNPlusOneSelects {

    /**
     * To comment on the reason why N+1 selects are allowed.
     * @return the reason why N+1 selects are allowed
     */
    String comment() default "";

}
