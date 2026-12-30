/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.QueryType;
import org.quickperf.sql.framework.ClassPath;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * How many times a statement was sent one by one, as counted by {@link OneByOneCounter}.
 */
class StatementCount implements Serializable {

    private final String sql;

    private final QueryType type;

    private final int value;

    private final boolean batched;

    private final boolean inARow;

    StatementCount(String sql, QueryType type, int value, boolean batched, boolean inARow) {
        this.sql = sql;
        this.type = type;
        this.value = value;
        this.batched = batched;
        this.inARow = inARow;
    }

    String getSql() {
        return sql;
    }

    int getValue() {
        return value;
    }

    /**
     * What to look at first in the code that sends the statement, then what can group the statements.
     * @param classPath to name only the methods and the properties of the frameworks that the test uses
     */
    List<String> getHints(ClassPath classPath) {
        if (batched) {
            return inARow ? hintsForBatchesInARow(classPath) : hintsForBatchesWithOtherStatementsBetween(classPath);
        }
        if (type != QueryType.INSERT) {
            return Collections.singletonList("Is it in a loop? One statement could change all the rows.");
        }
        if (classPath.containsHibernate()) {
            return Collections.singletonList("Is it in a loop? Does the entity have an IDENTITY id?");
        }
        return Collections.singletonList(classPath.containsJdbcRepository()
                ? "Is it in a loop? saveAll() or a JDBC batch can group these INSERTs."
                : "Is it in a loop? A JDBC batch can group these INSERTs.");
    }

    private List<String> hintsForBatchesInARow(ClassPath classPath) {
        // Before Panache, which the Spring Data JPA extension of Quarkus brings too
        if (classPath.containsJpaRepository()) {
            return hintsForBatchesInARow("saveAndFlush()", "saveAll()");
        }
        if (classPath.containsPanache()) {
            return hintsForBatchesInARow("persistAndFlush()", "persist(Iterable)");
        }
        if (classPath.containsHibernate()) {
            return Collections.singletonList("Is there a flush() or a transaction for each row?");
        }
        return Collections.singletonList(type == QueryType.INSERT && classPath.containsJdbcRepository()
                ? "Is there a saveAll() or an executeBatch() for each row?"
                : "Is there an executeBatch() for each row?");
    }

    private List<String> hintsForBatchesInARow(String methodThatFlushes, String methodThatGroups) {
        String cause = "Is there a flush(), a " + methodThatFlushes + " or a transaction for each row?";
        return type == QueryType.INSERT ? Arrays.asList(cause, methodThatGroups + " can group these INSERTs.")
                                        : Collections.singletonList(cause);
    }

    private List<String> hintsForBatchesWithOtherStatementsBetween(ClassPath classPath) {
        String cause = "Other statements come between.";
        if (type == QueryType.DELETE) {
            // Hibernate has no property to order the DELETEs
            return Arrays.asList(cause, "One statement could delete all the rows.");
        }
        if (!classPath.containsHibernate()) {
            return Arrays.asList(cause, "One JDBC batch for each statement can group the rows.");
        }
        if (classPath.containsQuarkusCore()) {
            // Quarkus sets hibernate.order_updates by default
            return Arrays.asList(cause, type == QueryType.INSERT
                    ? "quarkus.hibernate-orm.unsupported-properties.\"hibernate.order_inserts\"=true can group these INSERTs, without a flush() for each row."
                    : "Is there a flush() for each row?");
        }
        boolean springBoot = classPath.containsSpringDataJpa() && classPath.containsSpringBoot();
        String orderInserts = springBoot ? "spring.jpa.properties.hibernate.order_inserts=true" : "hibernate.order_inserts";
        String orderUpdates = springBoot ? "spring.jpa.properties.hibernate.order_updates=true" : "hibernate.order_updates";
        if (type == QueryType.INSERT) {
            return Arrays.asList(cause
                    , orderInserts + " can group these INSERTs, without a flush() for each row."
                    , "For the rows of a collection, such as a @ManyToMany, it is " + orderUpdates + ".");
        }
        return Arrays.asList(cause, orderUpdates + " can group these UPDATEs, without a flush() for each row.");
    }

}
