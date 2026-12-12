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
 * Cancels behavior of {@link DisableSameSelectTypesWithDifferentParamValues}.
 *
 * @deprecated Use {@link AllowNPlusOneSelects} instead.
 */
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface EnableSameSelectTypesWithDifferentParamValues {

    /**
     * To comment on the reason why the same select types with different parameter
     * values are enabled.
     * @return the reason why the same select types with different parameter values are enabled
     */
    String comment() default "";

}
