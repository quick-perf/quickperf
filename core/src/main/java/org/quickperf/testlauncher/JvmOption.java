/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testlauncher;

import java.util.Objects;

public class JvmOption {

    public static final JvmOption NONE = new JvmOption("");

    public static final JvmOption UNLOCK_EXPERIMENTAL_VM_OPTIONS =
            new JvmOption("-XX:+UnlockExperimentalVMOptions");

    public static final JvmOption ALWAYS_PRE_TOUCH = new JvmOption("-XX:+AlwaysPreTouch");
    
    private final String valueAsString;

    public JvmOption(String valueAsString) {
        this.valueAsString = valueAsString;
    }

    @Override
    public String toString() {
        return valueAsString;
    }

    public String asString() {
        return valueAsString;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        JvmOption jvmOption = (JvmOption) o;

        return Objects.equals(valueAsString, jvmOption.valueAsString);
    }

    @Override
    public int hashCode() {
        return valueAsString != null ? valueAsString.hashCode() : 0;
    }

}
