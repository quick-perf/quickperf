/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.sql;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import org.quickperf.sql.batch.WebRequest;
import org.springframework.util.ClassUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.List;

/**
 * Gives to QuickPerf the Spring MVC request that sends each SQL statement. Without it, {@code @ExpectJdbcBatching} would
 * fail when a test sends two requests that each save a row:
 * <pre>
 * mockMvc.perform(post("/books").content(dune));
 * mockMvc.perform(post("/books").content(emma));
 * </pre>
 * This test has nothing to improve: a JDBC batch cannot hold the rows of two requests. The following one has to fail,
 * because <code>saveAll()</code> can group the rows:
 * <pre>
 * bookRepository.save(dune);
 * bookRepository.save(emma);
 * </pre>
 * Both tests send the same INSERT two times, in two transactions, on the same thread. A real server can also process two
 * requests on the same thread, because it reuses its threads. Only the web request tells the two tests apart.
 * <p>
 * This class is in the Spring modules because <code>sql-annotations</code>, which counts the statements, does not depend
 * on Spring.
 */
class WebRequestListener implements QueryExecutionListener {

    private static final String ID = WebRequestListener.class.getName();

    // The application can be without spring-web
    private static final boolean SPRING_WEB_IS_PRESENT = ClassUtils.isPresent(
            "org.springframework.web.context.request.RequestContextHolder", WebRequestListener.class.getClassLoader());

    @Override
    public void beforeQuery(ExecutionInfo executionInfo, List<QueryInfo> queries) {
        if (SPRING_WEB_IS_PRESENT) {
            executionInfo.addCustomValue(WebRequest.CUSTOM_VALUE, currentWebRequest());
        }
    }

    @Override
    public void afterQuery(ExecutionInfo executionInfo, List<QueryInfo> queries) {}

    private static Object currentWebRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (requestAttributes == null) {
            return null;
        }
        try {
            // Spring creates several RequestAttributes for a request, with the same attributes
            Object id = requestAttributes.getAttribute(ID, RequestAttributes.SCOPE_REQUEST);
            if (id == null) {
                requestAttributes.setAttribute(ID, new Object(), RequestAttributes.SCOPE_REQUEST);
                // Read again: a mock of the request does not keep it
                id = requestAttributes.getAttribute(ID, RequestAttributes.SCOPE_REQUEST);
            }
            return id;
        } catch (RuntimeException e) {
            // For example, the request is finished. The SQL of the application must not fail
            return null;
        }
    }

}
