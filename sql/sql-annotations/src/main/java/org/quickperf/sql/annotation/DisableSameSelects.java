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
 * The <code>DisableSameSelects</code> annotation verifies that at least two same SELECT statements are not executed.
 * If so, the test will fail.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;DisableSameSelects</b>
 *      public void execute_same_select_twice() {
 *          <code>..</code>
 *      }
 * </pre>
 *
 * @deprecated Use {@link ExpectNoDuplicateSelects} instead.
 * @see EnableSameSelects
 */
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisableSameSelects {
}
