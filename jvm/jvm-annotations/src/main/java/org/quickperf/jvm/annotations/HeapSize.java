/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.annotations;

import org.quickperf.jvm.allocation.AllocationUnit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>HeapSize</code> annotation makes the test executed in a specific JVM with the given heap size.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)</b>
 *      public void execute() {
 *          <code>...</code>
 *      }
 * </pre>
 *
 * @see ExpectMaxHeapAllocation
 * @see ExpectNoHeapAllocation
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface HeapSize {

    /**
     * Heapsize <code>value</code> passed to the JVM.
     *
     * @return the heap size value
     */
    int value();

    /**
     * Allocation unit.
     *
     * @return the allocation unit of the heap size value
     */
    AllocationUnit unit();

}
