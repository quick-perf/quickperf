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
 * The <code>ExpectMaxDelete</code> annotation verifies the number of executed delete statements is not greater than the
 * specified value.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;ExpectMaxDelete(6)</b>
 *      public void execute_five_delete() {
 *          <code>..</code>
 *      }
 * </pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectMaxDelete {
	
    /**
     * Specifies a <code>value</code> (integer) to cause test method to fail if the number of delete
     * statements is greater. Note that if left empty, the assumed value will be zero.
     *
     * @return the maximum number of delete statements
     */
    int value() default 0;
	
}
