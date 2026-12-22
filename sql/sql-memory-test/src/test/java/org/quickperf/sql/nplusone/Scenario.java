/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import javax.persistence.EntityManager;
import java.util.List;

import static java.util.Arrays.asList;

/**
 * Some code executing SELECT statements, whether these statements are N+1 selects, and what
 * <code>ExpectNoNPlusOneSelects</code> is known to answer with its default threshold and with a threshold of 3.
 */
class Scenario {

    @FunctionalInterface
    interface Step {
        void execute(EntityManager entityManager, int rows);
    }

    private static final Step NOTHING = (entityManager, rows) -> { };

    final boolean nPlusOneSelects;

    private final String description;

    Step data = NOTHING;

    Step cacheWarmUp = NOTHING;

    Step code;

    boolean newDatabase;

    List<String> selectsWithThreeRows;

    Answer answerWithDefaultThreshold;

    Answer answerWithThresholdOf3;

    private Scenario(boolean nPlusOneSelects, String description) {
        this.nPlusOneSelects = nPlusOneSelects;
        this.description = description;
    }

    /** At least one more SELECT statement is executed for each additional row. */
    static Scenario nPlusOneSelects(String description) {
        return new Scenario(true, description);
    }

    static Scenario noNPlusOneSelects(String description) {
        return new Scenario(false, description);
    }

    Scenario data(Step data) {
        this.data = data;
        return this;
    }

    /** Executed before the test, in another persistence context. Without this step, the second-level cache is empty. */
    Scenario cacheWarmedUpBy(Step cacheWarmUp) {
        this.cacheWarmUp = cacheWarmUp;
        return this;
    }

    Scenario code(Step code) {
        this.code = code;
        return this;
    }

    /** Needed if the ids are generated: Hibernate keeps the state of the generators in the <code>EntityManagerFactory</code>. */
    Scenario withNewDatabase() {
        this.newDatabase = true;
        return this;
    }

    /** For each SELECT statement, the first table and the parameter values. */
    Scenario selectsWithThreeRows(String... selects) {
        this.selectsWithThreeRows = asList(selects);
        return this;
    }

    Scenario defaultThreshold(Answer answer) {
        this.answerWithDefaultThreshold = verify(answer);
        return this;
    }

    Scenario thresholdOf3(Answer answer) {
        this.answerWithThresholdOf3 = verify(answer);
        return this;
    }

    private Answer verify(Answer answer) {
        if (answer.nPlusOneSelects != nPlusOneSelects) {
            throw new IllegalStateException("The answer does not match the type of scenario: " + this);
        }
        return answer;
    }

    @Override
    public String toString() {
        return (nPlusOneSelects ? "N+1 selects: " : "no N+1 selects: ") + description;
    }

}
