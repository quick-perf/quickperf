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
 * <p><code>ExpectNoConnectionLeak</code> annotation allows detecting database connection leaks.
 *
 * <p>The test method will fail if the tested code gets a connection from {@link javax.sql.DataSource} but does not close it.
 *
 * @see ProfileConnection
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectNoConnectionLeak {

}
