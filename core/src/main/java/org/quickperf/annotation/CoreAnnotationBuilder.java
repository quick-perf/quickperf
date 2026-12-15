/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.annotation;

import java.lang.annotation.Annotation;

/**
 * <p>This class helps to build core annotations with a global scope.</p>
 *
 *@see <a href="https://github.com/quick-perf/doc/wiki/QuickPerf#annotation-scopes"><i>QuickPerf annotations
 *scopes</i></a>
 *@see org.quickperf.config.SpecifiableGlobalAnnotations
 */
public class CoreAnnotationBuilder {

    private CoreAnnotationBuilder() {}

    /**
     *Allows to build {@link org.quickperf.annotation.DebugQuickPerf} annotation.
     *
     * @return the built annotation
     */
    public static DebugQuickPerf debugQuickPerf() {
        return new DebugQuickPerf() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DebugQuickPerf.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.annotation.DisableGlobalAnnotations} annotation.
     *
     * @param comment the reason why global annotations are disabled
     * @return the built annotation
     */
    public static DisableGlobalAnnotations disableGlobalAnnotations(final String comment) {
        return new DisableGlobalAnnotations() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisableGlobalAnnotations.class;
            }
            @Override
            public String comment() {
                return comment;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.annotation.DisableGlobalAnnotations} annotation.
     *
     * @return the built annotation
     */
    public static DisableGlobalAnnotations disableGlobalAnnotations() {
        String comment = "";
        return disableGlobalAnnotations(comment);
    }

    /**
     *Allows to build {@link org.quickperf.annotation.DisableQuickPerf} annotation.
     *
     * @param comment the reason why QuickPerf annotations are disabled
     * @return the built annotation
     */
    public static DisableQuickPerf disableQuickPerf(final String comment) {
        return new DisableQuickPerf() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisableQuickPerf.class;
            }
            @Override
            public String comment() {
                return comment;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.annotation.DisableQuickPerf} annotation.
     *
     * @return the built annotation
     */
    public static DisableQuickPerf disableQuickPerf() {
        return disableQuickPerf("");
    }

    /**
     *Allows to build {@link org.quickperf.annotation.FunctionalIteration} annotation.
     *
     * @return the built annotation
     */
    public static FunctionalIteration functionalIteration() {
        return new FunctionalIteration() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return FunctionalIteration.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.annotation.DisplayAppliedAnnotations} annotation.
     *
     * @return the built annotation
     */
    public static DisplayAppliedAnnotations displayAppliedAnnotations() {
        return new DisplayAppliedAnnotations() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisplayAppliedAnnotations.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.annotation.MeasureExecutionTime} annotation.
     *
     * @return the built annotation
     */
    public static MeasureExecutionTime measureExecutionTime() {
        return new MeasureExecutionTime() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return MeasureExecutionTime.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.annotation.ExpectMaxExecutionTime} annotation.
     *
     * @param hours the maximum execution time in hours
     * @return the built annotation
     */
    public static ExpectMaxExecutionTime expectMaxExecutionTimeOfHours(final int hours) {
        return expectMaxExecutionTime(hours, 0, 0, 0);
    }

    /**
     *Allows to build {@link org.quickperf.annotation.ExpectMaxExecutionTime} annotation.
     *
     * @param minutes the maximum execution time in minutes
     * @return the built annotation
     */
    public static ExpectMaxExecutionTime expectMaxExecutionTimeOfMinutes(final int minutes) {
        return expectMaxExecutionTime(0, minutes, 0, 0);
    }

    /**
     *Allows to build {@link org.quickperf.annotation.ExpectMaxExecutionTime} annotation.
     *
     * @param seconds the maximum execution time in seconds
     * @return the built annotation
     */
    public static ExpectMaxExecutionTime expectMaxExecutionTimeOfSeconds(final int seconds) {
        return expectMaxExecutionTime(0, 0, seconds, 0);
    }

    /**
     *Allows to build {@link org.quickperf.annotation.ExpectMaxExecutionTime} annotation.
     *
     * @param ms the maximum execution time in milliseconds
     * @return the built annotation
     */
    public static ExpectMaxExecutionTime expectMaxExecutionTimeOfMilliSeconds(final int ms) {
        return expectMaxExecutionTime(0, 0, 0, ms);
    }

    /**
     *Allows to build {@link org.quickperf.annotation.ExpectMaxExecutionTime} annotation.
     *
     * @param hours the hours of the maximum execution time
     * @param minutes the minutes of the maximum execution time
     * @param seconds the seconds of the maximum execution time
     * @param milliSeconds the milliseconds of the maximum execution time
     * @return the built annotation
     */
    public static ExpectMaxExecutionTime expectMaxExecutionTime( final int hours, final int minutes
                                                               , final int seconds, final int milliSeconds) {
        return new ExpectMaxExecutionTime() {
            @Override
            public int hours() {
                return hours;
            }
            @Override
            public int minutes() {
                return minutes;
            }
            @Override
            public int seconds() {
                return seconds;
            }
            @Override
            public int milliSeconds() {
                return milliSeconds;
            }
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxExecutionTime.class;
            }
        };
    }

}
