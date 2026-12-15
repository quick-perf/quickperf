/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>ExpectMaxExecutionTime</code> annotation measures the execution time of the test method.
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;ExpectMaxExecutionTime(seconds = 2)</b>
 *      public void executeLongAPIcall() {
 *          <code>...</code>
 *      }
 * </pre>
 *
 * QuickPerf will give the following feedback on the console:<p> [QUICK PERF] Execution time of the test method: 5 s 289
 * ms (5 289 245 600 ns)
 *
 * <br><br>
 * <h3>Note:</h3>
 * Be cautious with time measurement results. It is a rough and first level result. Data has no meaning below the
 * ~second/millisecond. JIT warm-up, GC, or <a href="https://loonytek.com/2020/01/20/long-jvm-pauses-without-gc/">safe
 * points</a> can impact the measure and its reproducibility. We recommend <a href="https://openjdk.java.net/projects/code-tools/jmh/">JMH</a>
 * to do more in-depth experiments.
 *
 * @see MeasureExecutionTime
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectMaxExecutionTime {

    /**
     * Hours of the maximum execution time, added to the other elements.
     *
     * @return the hours of the maximum execution time
     */
    int hours() default 0;

    /**
     * Minutes of the maximum execution time, added to the other elements.
     *
     * @return the minutes of the maximum execution time
     */
    int minutes() default 0;

    /**
     * Seconds of the maximum execution time, added to the other elements.
     *
     * @return the seconds of the maximum execution time
     */
    int seconds() default 0;

    /**
     * Milliseconds of the maximum execution time, added to the other elements.
     *
     * @return the milliseconds of the maximum execution time
     */
    int milliSeconds() default 0;

}
