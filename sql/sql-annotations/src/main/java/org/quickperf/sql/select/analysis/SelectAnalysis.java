/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import org.quickperf.SystemProperties;
import org.quickperf.measure.PerfMeasure;
import org.quickperf.sql.IgnoredTables;
import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.HibernateSuggestion;
import org.quickperf.sql.framework.JdbcSuggestion;
import org.quickperf.sql.framework.MicronautSuggestion;
import org.quickperf.unit.Count;
import org.quickperf.unit.NoUnit;

import java.util.List;

import static java.lang.System.*;

public class SelectAnalysis implements PerfMeasure {

    private final Count selectNumber;

    private final List<SameSelectTypesWithDifferentParamValues> selectsWithDifferentParamValues;

    private final Count sameSelectsNumber;

    /**
     * A SELECT and the number of different parameter values it is executed with.
     */
    public static class SameSelectTypesWithDifferentParamValues {

        static final SameSelectTypesWithDifferentParamValues NONE = new SameSelectTypesWithDifferentParamValues("", 0);

        private final String select;

        private final int paramValuesNumber;

        SameSelectTypesWithDifferentParamValues(String select, int paramValuesNumber) {
            this.select = select;
            this.paramValuesNumber = paramValuesNumber;
        }

        public boolean evaluate() {
            return paramValuesNumber >= 2;
        }

        public String getSelect() {
            return select;
        }

        public int getParamValuesNumber() {
            return paramValuesNumber;
        }

        public String getSuggestionToFixIt() {
            return getNPlusOneSelectAlert();
        }

    }

    public static String getNPlusOneSelectAlert() {

        if(SystemProperties.SIMPLIFIED_SQL_DISPLAY.evaluate()) {
            return "";
        }

        return lineSeparator()
             + lineSeparator()
             + JdbcSuggestion.SERVER_ROUND_TRIPS.getMessage()
             + getNPlusOneFrameworkMessage();

    }

    public static String getNPlusOneFrameworkMessage() {
        if(ClassPath.INSTANCE.containsHibernate()) {
            return lineSeparator() + HibernateSuggestion.N_PLUS_ONE_SELECT.getMessage();
        }
        if(ClassPath.INSTANCE.containsMicronautData()) {
            return lineSeparator() + MicronautSuggestion.N_PLUS_ONE_SELECT.getMessage();
        }
        return "";
    }

    public SelectAnalysis(int selectNumber
                        , int sameSelectsNumber
                        , List<SameSelectTypesWithDifferentParamValues> selectsWithDifferentParamValues) {
        this.selectNumber = new Count(selectNumber);
        this.sameSelectsNumber = new Count(sameSelectsNumber);
        this.selectsWithDifferentParamValues = selectsWithDifferentParamValues;
    }

    public Count getSelectNumber() {
        return selectNumber;
    }

    public boolean hasOnlySameSelects() {
        return selectNumber.isEqualTo(sameSelectsNumber);
    }

    /**
     * @return the SELECT executed with the greatest number of different parameter values. The ones that only read tables
     * of the Spring Batch metadata are ignored.
     */
    public SameSelectTypesWithDifferentParamValues getSameSelectTypesWithDifferentParamValues() {
        return getSameSelectTypesWithDifferentParamValuesIgnoring();
    }

    /**
     * @param tables the names of the tables to ignore in addition to the ones of the Spring Batch metadata
     * @return the SELECT executed with the greatest number of different parameter values. The ones that only read ignored
     * tables are ignored.
     */
    public SameSelectTypesWithDifferentParamValues getSameSelectTypesWithDifferentParamValuesIgnoring(String... tables) {
        IgnoredTables ignoredTables = new IgnoredTables(tables);
        SameSelectTypesWithDifferentParamValues greatest = SameSelectTypesWithDifferentParamValues.NONE;
        for (SameSelectTypesWithDifferentParamValues select : selectsWithDifferentParamValues) {
            // A SELECT that also reads another table is not ignored: it can be an N+1 select on this other table
            if (select.getParamValuesNumber() > greatest.getParamValuesNumber()
             && !ignoredTables.containAll(SelectedTables.of(select.getSelect()))) {
                greatest = select;
            }
        }
        return greatest;
    }

    public boolean hasSameSelects() {
        return sameSelectsNumber.isGreaterThan(Count.ZERO);
    }

    @Override
    public SelectAnalysis getValue() {
        return this;
    }

    @Override
    public NoUnit getUnit() {
        return NoUnit.INSTANCE;
    }

    @Override
    public String getComment() {
        return null;
    }
}
