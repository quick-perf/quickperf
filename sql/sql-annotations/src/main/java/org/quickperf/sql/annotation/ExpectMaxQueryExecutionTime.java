/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * The <code>ExpectMaxQueryExecutionTime</code> annotation verifies the query execution time is not greater than the
 * specified value. If so, the test will fail.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;ExpectMaxQueryExecutionTime(thresholdInMilliSeconds = 2)</b>
 *      public void execute() {
 *          <code>..</code>
 *      }
 * </pre>
 */
@Retention(RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectMaxQueryExecutionTime {

    /**
     * Specifies a <code>value</code> (integer) to cause test method to fail if any query has a greater execution time.
     * Note that if left empty, the assumed value will be zero.
     *
     * @return the maximum execution time of a query in milliseconds
     */
    int thresholdInMilliSeconds() default 0;

}
