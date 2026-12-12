/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

public interface SystemProperty<T> {

    T evaluate();

    String buildForJvm(String propertyValue);

}
