/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.time;

import org.quickperf.measure.AbstractComparablePerfMeasure;

import java.util.concurrent.TimeUnit;

public class ExecutionTime extends AbstractComparablePerfMeasure<ExecutionTime> {
	
	private final Long value;
	
	private final TimeUnit unit;

	public ExecutionTime(Long value, TimeUnit timeUnit) {
		this.value = value;
		this.unit = timeUnit;
	}

	public ExecutionTime(int value, TimeUnit unit) {
		this.value = (long) value;
		this.unit = unit;
	}
	
	@Override
	public String getComment() {
		return "";
	}
	
	@Override
	public TimeUnit getUnit() {
		return this.unit;
	}
	
	@Override
	public Long getValue() {
		return this.value;
	}
	
	@Override
	public int compareTo(ExecutionTime other) {
		long currentTimeInNanos =  TimeUnit.NANOSECONDS.convert(value, unit);
		long otherTimeInNanos = TimeUnit.NANOSECONDS.convert(other.value, other.unit);
		return Long.compare(currentTimeInNanos, otherTimeInNanos);
	}
	
	@Override
	public String toString() {
		return this.unit.toMillis(value) + " ms";
	}

}
