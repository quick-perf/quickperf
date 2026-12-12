/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;

public class NotSerializableThrowable extends Throwable {

    private final NotSerializableInnerClass notSerializableInnerClass = new NotSerializableInnerClass();

    class NotSerializableInnerClass { }

}
