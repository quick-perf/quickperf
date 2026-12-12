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
 * The <code>ExpectNoDuplicateSelects</code> annotation verifies that no duplicate SELECT statements are executed.
 * Duplicate SELECT statements are same SELECT statements executed with the same parameter values. If so, the test
 * will fail.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;ExpectNoDuplicateSelects</b>
 *      public void execute_same_select_twice() {
 *          <code>..</code>
 *      }
 * </pre>
 *
 * @see AllowDuplicateSelects
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectNoDuplicateSelects {
}
