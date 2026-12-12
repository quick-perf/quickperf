/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.perfrecording;

/**
 * A {@link RecordablePerformance} recording what the thread building the test
 * execution context executes, from the code executed before the test method
 * to the code executed after it.
 * <p>
 * A test framework executing this code on another thread, such as JUnit 4
 * under a {@code Timeout} rule, calls {@link #bindToCurrentThread()} on that
 * thread before executing it, and {@link RecordablePerformance#cleanResources()}
 * on the same thread after it, which unbinds the recorder from the thread.
 */
public interface ThreadBoundPerfRecorder {

    /**
     * Also records what the current thread executes. Does nothing if the
     * recorder already records it.
     */
    void bindToCurrentThread();

}
