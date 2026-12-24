/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework;

import org.quickperf.sql.annotation.DisplaySql;
import org.quickperf.sql.annotation.DisplaySqlOfTestMethodBody;

public enum QuarkusSuggestion implements QuickPerfSuggestion {

    N_PLUS_ONE_SELECT {
        @Override
        public String getMessage() {
            return    System.lineSeparator()
                    + System.lineSeparator()
                    + "\t* With Quarkus, you can write the JOIN FETCH in a Panache query:"
                    + System.lineSeparator()
                    + "\t      find(\"from Player p left join fetch p.team\")"
                    + System.lineSeparator()
                    + "\t  or in the @Query of a Spring Data JPA repository";
        }
    },

    // Quarkus orders the updates unless hibernate.order_updates is set, and Hibernate 6 batches the versioned data by
    // default. Quarkus has no property to order the inserts.
    BATCHING {
        @Override
        public String getMessage() {

            return System.lineSeparator()
                    + "\tYou should check that quarkus.hibernate-orm.jdbc.statement-batch-size property has a positive value in application.properties."
                    + System.lineSeparator()
                    + "\tFor a named persistence unit, the property is quarkus.hibernate-orm.\"persistence-unit-name\".jdbc.statement-batch-size."
                    + System.lineSeparator()
                    + "\tA batch size value between 5 and 30 is generally recommended."
                    + System.lineSeparator()
                    + System.lineSeparator()
                    + "\tNote that IDENTITY generator disables JDBC batching: https://stackoverflow.com/questions/27697810/hibernate-disabled-insert-batching-when-using-an-identity-identifier"
                    + System.lineSeparator()
                    + System.lineSeparator()
                    + "\tQuarkus orders updates by default. Ordering inserts is also recommended. To do this, add following property in application.properties:"
                    + System.lineSeparator()
                    + "\t\t" + "quarkus.hibernate-orm.unsupported-properties.\"hibernate.order_inserts\"=true"
                    + System.lineSeparator()
                    + "\tFor a named persistence unit:"
                    + System.lineSeparator()
                    + "\t\t" + "quarkus.hibernate-orm.\"persistence-unit-name\".unsupported-properties.\"hibernate.order_inserts\"=true"
                    + System.lineSeparator()
                    + "\tThis paper explains why: https://abramsm.wordpress.com/2008/04/23/hibernate-batch-processing-why-you-may-not-be-using-it-even-if-you-think-you-are/"
                    + System.lineSeparator()
                    + System.lineSeparator()
                    + "\tUse @" + DisplaySqlOfTestMethodBody.class.getSimpleName()
                    + " or @" + DisplaySql.class.getSimpleName() + " to display JDBC executions.";
        }
    }

}
