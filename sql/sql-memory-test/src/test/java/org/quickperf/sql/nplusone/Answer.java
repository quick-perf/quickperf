/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import java.util.SortedSet;
import java.util.TreeSet;

import static java.util.Arrays.asList;

/**
 * What <code>ExpectNoNPlusOneSelects</code> is known to answer for a {@link Scenario}, according to the number of rows.
 * Several answers are known errors: false negatives and false positives.
 */
class Answer {

    private static final int MIN_ROWS = 2;

    private static final int MAX_ROWS = 20;

    private static final int NEVER = Integer.MAX_VALUE;

    final boolean nPlusOneSelects;

    private final int reportedFrom;

    private Answer(boolean nPlusOneSelects, int reportedFrom) {
        this.nPlusOneSelects = nPlusOneSelects;
        this.reportedFrom = reportedFrom;
    }

    // Correct answers

    static Answer reported() {
        return new Answer(true, MIN_ROWS);
    }

    static Answer notReported() {
        return new Answer(false, NEVER);
    }

    // Known false negatives

    /** Known false negative: the N+1 selects are only reported from this number of rows. */
    static Answer missedBelow(int rows) {
        return new Answer(true, rows);
    }

    /** Known false negative, whatever the number of rows. */
    static Answer alwaysMissed() {
        return new Answer(true, NEVER);
    }

    // Known false positives

    /** Known false positive. */
    static Answer wronglyReported() {
        return new Answer(false, MIN_ROWS);
    }

    /** Known false positive from this number of rows. */
    static Answer wronglyReportedFrom(int rows) {
        return new Answer(false, rows);
    }

    boolean isReportedWith(int rows) {
        return rows >= reportedFrom;
    }

    /** With the number of rows changing the answer, and the one just below. */
    SortedSet<Integer> numbersOfRowsToVerify() {
        SortedSet<Integer> numbersOfRows = new TreeSet<>(asList(MIN_ROWS, 3, MAX_ROWS));
        if (reportedFrom > MIN_ROWS && reportedFrom <= MAX_ROWS) {
            numbersOfRows.add(reportedFrom - 1);
            numbersOfRows.add(reportedFrom);
        }
        return numbersOfRows;
    }

}
