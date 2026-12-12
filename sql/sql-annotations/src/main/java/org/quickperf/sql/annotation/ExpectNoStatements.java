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
 * The <code>ExpectNoStatements</code> annotation verifies that no {@link java.sql.Statement} is used to execute the
 * queries. Only {@link java.sql.PreparedStatement} and {@link java.sql.CallableStatement} are expected. If a
 * {@link java.sql.Statement} is used, the test will fail.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;ExpectNoStatements</b>
 *      public void execute_queries_with_prepared_statements() {
 *          <code>..</code>
 *      }
 * </pre>
 *
 * @see AllowStatements
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectNoStatements {
}
