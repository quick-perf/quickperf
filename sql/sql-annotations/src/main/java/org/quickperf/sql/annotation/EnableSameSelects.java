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
 * Cancels behavior of {@link DisableSameSelects}.
 *
 * @deprecated Use {@link AllowDuplicateSelects} instead.
 */
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface EnableSameSelects {

    /**
     * To comment on the reason why the same selects are enabled.
     * @return the reason why the same selects are enabled
     */
    String comment() default "";

}
