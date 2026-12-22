/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select;

import org.quickperf.SystemProperties;
import org.quickperf.issue.PerfIssue;
import org.quickperf.issue.VerifiablePerformanceIssue;
import org.quickperf.sql.annotation.ExpectNoNPlusOneSelects;
import org.quickperf.sql.formatter.QuickPerfSqlFormatter;
import org.quickperf.sql.select.analysis.SelectAnalysis;
import org.quickperf.sql.select.analysis.SelectAnalysis.SameSelectTypesWithDifferentParamValues;

import static java.lang.System.lineSeparator;

public class HasNPlusOneSelectsVerifier implements VerifiablePerformanceIssue<ExpectNoNPlusOneSelects, SelectAnalysis> {

    public static final HasNPlusOneSelectsVerifier INSTANCE = new HasNPlusOneSelectsVerifier();

    // With 1, a single SELECT would be reported
    private static final int MIN_THRESHOLD = 2;

    private HasNPlusOneSelectsVerifier() { }

    @Override
    public PerfIssue verifyPerfIssue(ExpectNoNPlusOneSelects annotation, SelectAnalysis selectAnalysis) {

        int threshold = annotation.threshold();

        if (threshold < MIN_THRESHOLD) {
            return new PerfIssue("The threshold of @ExpectNoNPlusOneSelects has to be at least " + MIN_THRESHOLD
                               + ", but it is " + threshold);
        }

        SameSelectTypesWithDifferentParamValues sameSelectTypesWithDifferentParamValues =
                selectAnalysis.getSameSelectTypesWithDifferentParamValuesIgnoring(annotation.ignoredTables());

        if (sameSelectTypesWithDifferentParamValues.getParamValuesNumber() >= threshold) {
            return new PerfIssue("Same SELECT types with different parameter values"
                               + buildDetails(sameSelectTypesWithDifferentParamValues, annotation.ignoredTables()));
        }

        return PerfIssue.NONE;

    }

    private String buildDetails(SameSelectTypesWithDifferentParamValues sameSelectTypesWithDifferentParamValues
                              , String[] ignoredTables) {

        if (SystemProperties.SIMPLIFIED_SQL_DISPLAY.evaluate()) {
            return "";
        }

        int paramValuesNumber = sameSelectTypesWithDifferentParamValues.getParamValuesNumber();

        int thresholdAcceptingTheSelects = paramValuesNumber + 1;

        return    lineSeparator()
                + lineSeparator()
                + "This SELECT is executed with " + paramValuesNumber + " different parameter values:"
                + lineSeparator()
                + QuickPerfSqlFormatter.INSTANCE.formatQuery(sameSelectTypesWithDifferentParamValues.getSelect())
                + sameSelectTypesWithDifferentParamValues.getSuggestionToFixIt()
                + lineSeparator()
                + lineSeparator()
                + "If these are separate reads and not an N+1 select, you can use"
                + " @ExpectNoNPlusOneSelects(threshold = " + thresholdAcceptingTheSelects
                + format(ignoredTables) + ") on the test method."
                + lineSeparator()
                + "QuickPerf will then report an N+1 select only if a SELECT of the test is executed with at least "
                + thresholdAcceptingTheSelects + " different parameter values."
                + lineSeparator()
                + "The test data has to be large enough to detect a real one: for example, "
                + thresholdAcceptingTheSelects + " players of " + thresholdAcceptingTheSelects + " different teams, not "
                + thresholdAcceptingTheSelects + " players of the same team.";

    }

    // The proposed annotation replaces the one of the class or the global one, with its ignored tables
    private String format(String[] ignoredTables) {
        if (ignoredTables.length == 0) {
            return "";
        }
        StringBuilder tables = new StringBuilder();
        for (String table : ignoredTables) {
            tables.append(tables.length() == 0 ? "" : ", ")
                  .append('"').append(table.replace("\\", "\\\\")).append('"');
        }
        return ", ignoredTables = {" + tables + "}";
    }

}
