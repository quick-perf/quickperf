/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.annotations;

import org.quickperf.writer.DefaultWriterFactory;
import org.quickperf.writer.WriterFactory;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>MeasureHeapAllocation</code> annotation measures the heap allocation of the test method thread.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface MeasureHeapAllocation {

    /**
     * Default value of {@link #format()}, the format used to print the measured heap allocation.
     */
    String QUICK_PERF_MEASURED_HEAP_ALLOCATION_DEFAULT_FORMAT = "[QUICK PERF] Measured heap allocation (test method thread): %s\n";

    /**
     * Provides the format used to print the measured heap allocation on the console. This format
     * will be called with a preformatted allocation as a String. So the only element you can
     * use in this format is <code>%s</code>.
     *
     * The default value is <code>[QUICK PERF] Measured heap allocation (test method thread): %s</code>
     *
     * @return the format used to print the measured heap allocation on the console
     */
    String format() default QUICK_PERF_MEASURED_HEAP_ALLOCATION_DEFAULT_FORMAT;

    /**
     * <p>Allows you to provide a way to build a <code>Writer</code> instance to print your messages.
     * The <code>WriterFactory</code> class is used to built this <code>Writer</code>.
     * </p>
     * <p>This <code>WriterFactory</code> class is constructed using reflection, so it should have an empty
     * constructor. If it does not an exception will be raised and the default <code>Writer</code> will be used.
     * </p>
     * <p>The default value <code>DefaultWriterFactory</code> builds a <code>Writer</code> that writes to
     * <code>System.out</code>. In case an exception is raised in the use of a provided factory, the system
     * falls back on this default value.</p>
     *
     * @return a class that implements the <code>WriterFactory</code> interface
     * @see org.quickperf.writer.WriterFactory
     */
    Class<? extends WriterFactory> writerFactory()
            default DefaultWriterFactory.class;
}