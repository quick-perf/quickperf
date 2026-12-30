/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql;

import io.quarkus.arc.Arc;
import io.quarkus.arc.ArcContainer;
import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
import jakarta.enterprise.context.ContextNotActiveException;
import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import org.quickperf.sql.batch.WebRequest;

import java.util.List;

/**
 * Gives to QuickPerf the HTTP request that sends each SQL statement. A task that the request submits to the
 * {@code ManagedExecutor} belongs to the same request: Quarkus gives it the CDI request context of the request.
 * <p>
 * Neither the CDI request context itself nor the context of Vert.x: a loop can activate a request context for each row,
 * outside a request, and each task submitted to the {@code ManagedExecutor} has its own context of Vert.x.
 */
final class HttpRequestListener implements QueryExecutionListener {

    @Override
    public void beforeQuery(ExecutionInfo executionInfo, List<QueryInfo> queries) {
        executionInfo.addCustomValue(WebRequest.CUSTOM_VALUE, currentHttpRequest());
    }

    // Called after the listener of QuickPerf, added first. QuickPerf keeps the executions until the end of the test: with
    // their request, it would also keep its body
    @Override
    public void afterQuery(ExecutionInfo executionInfo, List<QueryInfo> queries) {
        executionInfo.addCustomValue(WebRequest.CUSTOM_VALUE, null);
    }

    /** @return false in an application without quarkus-vertx-http */
    static boolean canFindTheRequests() {
        try {
            Class.forName("io.quarkus.vertx.http.runtime.CurrentVertxRequest", false, HttpRequestListener.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static Object currentHttpRequest() {
        ArcContainer container = Arc.container();
        // Null when the application is stopped
        if (container == null) {
            return null;
        }
        try {
            CurrentVertxRequest currentVertxRequest = container.instance(CurrentVertxRequest.class).get();
            return currentVertxRequest == null ? null : currentVertxRequest.getCurrent();
        } catch (ContextNotActiveException e) {
            // For example, a task still running after the end of the request
            return null;
        }
    }

}
