/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.allocation;

/**
 * An <code>AllocationUnit</code> represents RAM allocations at a given unit of granularity.
 */
public enum AllocationUnit {

    /**
     * Allocation unit representing one byte
     */
    BYTE(1) {
          @Override
          public String toShortString() {
              return "B";
          }
          @Override
          public String toString() {
              return "bytes";
          }
      }
    ,
    /**
     * Allocation unit representing 1024 bytes
     */
    KILO_BYTE(1024) {
        @Override
        public String toShortString() {
            return "KiB";
        }
        @Override
        public String toString() {
            return "Kilo bytes";
        }
    }
    ,
    /**
     * Allocation unit representing 1024<sup>2</sup> bytes
     */
    MEGA_BYTE(1024 * 1024) {
        @Override
        public String toShortString() {
            return "MiB";
        }
        @Override
        public String toString() {
            return "Mega bytes";
        }
    }
    ,
    /**
     * Allocation unit representing 1024<sup>3</sup> bytes
     */
    GIGA_BYTE(1024 * 1024 * 1024) {
        @Override
        public String toShortString() {
            return "GiB";
        }
        @Override
        public String toString() {
            return "Giga bytes";
        }
    }
    ;

    private final int valueInBytes;

    AllocationUnit(int valueInBytes) {
        this.valueInBytes = valueInBytes;
    }

    /**
     * Returns the number of bytes of this allocation unit.
     *
     * @return the number of bytes of this allocation unit
     */
    public int getValueInBytes() {
        return valueInBytes;
    }

    /**
     * Returns the short name of this allocation unit: <code>B</code>, <code>KiB</code>, <code>MiB</code> or
     * <code>GiB</code>.
     *
     * @return the short name of this allocation unit
     */
    public abstract String toShortString();

}
