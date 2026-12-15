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
 * The <code>ExpectMaxSelectedColumn</code> annotation verifies the number of updated columns is not greater than the
 * specified value.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;ExpectSelectedColumn(5)</b>
 *      public void select_on_four_columns() {
 *          <code>..</code>
 *      }
 * </pre>
 *
 * @see <a href="https://github.com/quick-perf/doc/wiki/Why-limit-the-number-of-selected-columns">Why limit the number of selected columns ?</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectMaxSelectedColumn {

    /**
     * Specifies a <code>value</code> (integer) to cause test method to fail if the number of selected
     * columns is greater. Note that if left empty, the assumed value will be zero.
     *
     * @return the maximum number of selected columns
     */
    int value() default 0;

}
