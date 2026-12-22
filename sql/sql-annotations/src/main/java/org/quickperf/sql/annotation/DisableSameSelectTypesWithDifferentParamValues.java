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
 * The <code>DisableSameSelectTypesWithDifferentParamValues</code> annotation verifies that same SELECT statements are
 * not executed with different parameter values. If so, the test will fail.
 *
 * This annotation can reveal some N+1 selects.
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
* @deprecated Use {@link ExpectNoNPlusOneSelects} instead. If both annotations are applied to a test, on the test method, on
* the class or globally, only {@link ExpectNoNPlusOneSelects} is verified, with its threshold.
* @see EnableSameSelectTypesWithDifferentParamValues
*/
@Deprecated
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface DisableSameSelectTypesWithDifferentParamValues {
}
