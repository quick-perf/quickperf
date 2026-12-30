/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

/**
 * The web request that sends an SQL statement, given by the QuickPerf modules of the web frameworks.
 * <p>
 * Two requests that each save a book, and two calls of <code>save()</code> in a test, send the same SQL in the same
 * transactions. Only the web request tells them apart.
 */
public class WebRequest {

    /**
     * The name of the custom value of an {@link net.ttddyy.dsproxy.ExecutionInfo} that holds the web request. A listener
     * of the proxy sets it before the query, with the same object during the whole request.
     */
    public static final String CUSTOM_VALUE = WebRequest.class.getName();

    private WebRequest() {}

}
