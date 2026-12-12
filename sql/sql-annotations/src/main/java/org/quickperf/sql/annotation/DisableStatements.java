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
 * The <code>DisableStatements</code> annotation ensures
 * {@link java.sql.PreparedStatement} or {@link java.sql.CallableStatement}
 * is used to execute the queries. The test will fail with a
 * {@link java.sql.Statement}.
 *
 * @deprecated Use {@link ExpectNoStatements} instead.
 * @see EnableStatements
 */
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisableStatements {

}
