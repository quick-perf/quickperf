/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.gc;

import org.quickperf.testlauncher.JvmOption;

import java.util.Collections;
import java.util.List;

import static java.util.Arrays.asList;

/** Garbage Collector type**/
public enum GC {

    /**
     * Default Garbage Collector of the JVM: no JVM option is added to select a Garbage Collector.
     */
    DEFAULT(Collections.singletonList(JvmOption.NONE))

    ,
    /**
     * See <a href= "https://openjdk.java.net/jeps/318">Epsilon GC - Doc 1</a> and
     * <a href= "https://shipilev.net/jvm/diy-gc/#_epsilon_gc">Epsilon GC - Doc 2</a>
     */
    EPSILON_GC(asList( JvmOption.UNLOCK_EXPERIMENTAL_VM_OPTIONS
                       , JvmOption.ALWAYS_PRE_TOUCH
                       , new JvmOption("-XX:+UseEpsilonGC")
                       )
                )

    ,
    /**
     *See <a href= "https://wiki.openjdk.java.net/display/zgc/Main">ZGC documentation</a>
     */
    ZGC(asList( JvmOption.UNLOCK_EXPERIMENTAL_VM_OPTIONS
                 , new JvmOption("-XX:+UseZGC")
                 )
          )

    ,
    /**
     *See <a href= "https://wiki.openjdk.java.net/display/shenandoah/Main">Shenandoah documentation</a>
     */
    SHENANDOAH(asList( JvmOption.UNLOCK_EXPERIMENTAL_VM_OPTIONS
                       , new JvmOption("-XX:+UseShenandoahGC")
                       )
                )
    ;

    private final List<JvmOption> jvmOptions;

    GC(List<JvmOption> jvmOptions) {
        this.jvmOptions = jvmOptions;
    }

    /**
     * Returns the JVM options given to the JVM executing the test to use this Garbage Collector.
     *
     * @return the JVM options to use this Garbage Collector
     */
    public List<JvmOption> getJvmOptions() {
        return jvmOptions;
    }

}
