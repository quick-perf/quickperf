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
 * <p>The <code>ExpectJdbcQueryExecution</code> annotation verifies the number of JDBC query
 * executions (<i>executeQuery</i>, <i>executeUpdate</i>, <i>execute</i>,
 * <i>executeLargeUpdate</i>, <i>executeBatch</i>, <i>executeLargeBatch</i>). See
 * <a href="http://ttddyy.github.io/datasource-proxy/docs/current/user-guide/index.html">
 * datasource-proxy user guide</a> about JDBC query executions.
 * <p>Each JDBC execution triggers one or several JDBC roundtrips. For example, if a SELECT
 * statement returns a row number greater than JDBC fetch size, the retrieval of all rows will
 * need several JDBC roundtrips.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectJdbcQueryExecution {

    /**
     * Specifies a <code>value</code> to cause the test method to fail if the number of JDBC query
     * executions (<i>executeQuery</i>, <i>executeUpdate</i>, <i>execute</i>,
     * <i>executeLargeUpdate</i>, <i>executeBatch</i>, <i>executeLargeBatch</i>) is not equal.
     * Note that if left empty, the assumed value will be one.
     *
     * @return the expected number of JDBC query executions
     */
    int value() default 1;

}
