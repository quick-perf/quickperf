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
 * The <code>ExpectNoNPlusOneSelects</code> annotation verifies that no N+1 selects are executed. N+1 selects are
 * detected as same SELECT statements executed with different parameter values. If so, the test will fail. The SELECT
 * statements reading the tables of the Spring Batch metadata are ignored.
 *
 * <br><br>
 * Reading rows page by page can also make the test fail, although it is not an N+1 select: the same SELECT statement
 * can be executed for each page, with a different position.
 *
 * <br><br>
 * <h3>Example:</h3>
 * A test using this annotation and generating the statements below will fail.
 * <pre>
 *select
 *   team0_.id as id1_1_0_,
 *   team0_.name as name2_1_0_
 *from
 *   Team team0_
 *where team0_.id=?
 *
 *Params:[(1)]
 * </pre>
 * <pre>
 *select
 *   team0_.id as id1_1_0_,
 *   team0_.name as name2_1_0_
 *from
 *   Team team0_
 *where team0_.id=?
 *
 *Params:[(2)]
 * </pre>
 *
 * @see AllowNPlusOneSelects
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectNoNPlusOneSelects {
}
