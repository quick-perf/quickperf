/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.sql;

/**
 * Marker interface carried by every {@code DataSource} proxy built by {@link QuickPerfProxyBeanPostProcessor}. The
 * post-processor uses it to recognize a {@code DataSource} that it already proxied, also when another
 * {@code DataSource} bean delegates to it, so that each SQL statement is recorded once. Do not implement it: the
 * post-processor does not proxy a {@code DataSource} implementing it.
 */
public interface QuickPerfProxiedDataSource {
}
