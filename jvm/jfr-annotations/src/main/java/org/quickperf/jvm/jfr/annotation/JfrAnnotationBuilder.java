/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr.annotation;

import java.lang.annotation.Annotation;

/**
 * <p>This class helps to build JDK Flight Recording (JFR) annotations with a global scope.</p>
 *
 *@see <a href="https://github.com/quick-perf/doc/wiki/QuickPerf#annotation-scopes"><i>QuickPerf annotations
 *scopes</i></a>
 *@see org.quickperf.config.SpecifiableGlobalAnnotations
 */
public class JfrAnnotationBuilder {

    private JfrAnnotationBuilder() { }

    /**
     *Allows to build {@link ProfileJvm} annotation.
     *
     * @return the built annotation
     */
    public static ProfileJvm profileJvm() {
        return new ProfileJvm() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ProfileJvm.class;
            }
        };
    }

    /**
     *Allows to build {@link ExpectNoJvmIssue} annotation.
     *
     * @return the built annotation
     */
    public static ExpectNoJvmIssue expectNoJvmIssue() {
        return new ExpectNoJvmIssue() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectNoJvmIssue.class;
            }
            @Override
            public int score() {
                return 60;
            }
        };
    }

    /**
     *Allows to build {@link ExpectNoJvmIssue} annotation.
     *
     * @param score the score that each JMC rule is expected to stay below
     * @return the built annotation
     */
    public static ExpectNoJvmIssue expectNoJvmIssue(final int score) {
        return new ExpectNoJvmIssue() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectNoJvmIssue.class;
            }
            @Override
            public int score() {
                return score;
            }
        };
    }

}
