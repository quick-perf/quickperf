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
 *This annotation displays on the console the SQL statements produced during the test execution.
 * <p>
 * Compared to {@link DisplaySqlOfTestMethodBody}, this annotation also displays SQL statements
 * before (JUnit 4: &#064;Before, &#064;BeforeClass) and after (JUnit 4: &#064;After, &#064;AfterClass) the execution of the test method
 * body. <br>
 * <p>
 * We don't recommend committing this annotation. Indeed, the SQL statements would pollute the logs
 * and may slow down the continuous integration build.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;DisplaySql</b>
 *      public void sql_batch_execution() {
 *          <code>..</code>
 *      }
 * </pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisplaySql {
}
