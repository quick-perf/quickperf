/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>ExpectNoNPlusOneSelects</code> annotation verifies that no N+1 selects are executed. N+1 selects are
 * detected as the same SELECT statement executed with at least {@link #threshold()} different parameter values, 2 by
 * default, in any order. If so, the test will fail. The SELECT statements that only read tables of the Spring Batch
 * metadata, or {@link #ignoredTables()}, are ignored.
 *
 * <br><br>
 * <h3>Example:</h3>
 * A test using this annotation and generating the statements below will fail.
 * <pre>
 *select
 *   team0_.id as id1_1_0_,
 *   team0_.name as name2_1_0_
 *from
 *   Team team0_
 *where team0_.id=?
 *
 *Params:[(1)]
 * </pre>
 * <pre>
 *select
 *   team0_.id as id1_1_0_,
 *   team0_.name as name2_1_0_
 *from
 *   Team team0_
 *where team0_.id=?
 *
 *Params:[(2)]
 * </pre>
 *
 * <br><br>
 * <h3>False positives:</h3>
 * QuickPerf does not know which code executes the statements. The test can also fail without an N+1 select if the same
 * SELECT statement is executed for a few known values: a home team then an away team, several pages of rows, two entities
 * saved with an id set by the application... The threshold can then be increased:
 * <pre>
 *      <b>&#064;ExpectNoNPlusOneSelects(threshold = 3)</b>
 *      public void find_home_team_and_away_team() {
 *          <code>..</code>
 *      }
 * </pre>
 *
 * @see AllowNPlusOneSelects
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectNoNPlusOneSelects {

    /**
     * Specifies a <code>threshold</code> (integer) to cause the test method to fail if the same SELECT statement is
     * executed with at least this number of different parameter values. It has to be at least 2.
     *
     * <br><br>
     * N+1 selects are not detected if the threshold is greater than the number of rows of the test data. The rows also
     * need different related entities: ten players of two teams only give two different parameter values. With a
     * threshold of 3, the test data needs at least three players of three different teams.
     *
     * @return the number of different parameter values from which the test fails
     */
    int threshold() default 2;

    /**
     * Specifies the names of the tables to ignore, such as the ones of the settings or of a scheduler:
     * <pre>
     *      <b>&#064;ExpectNoNPlusOneSelects(ignoredTables = {"SETTINGS", "QRTZ_TRIGGERS"})</b>
     * </pre>
     * A SELECT statement is ignored if all its tables are ignored, including the ones of its joins and subqueries. If it
     * also reads another table, it can still make the test fail.
     *
     * <br><br>
     * The name is the one of the table in the SQL statements, not the one of the entity. The case is ignored and the
     * schema is optional: <code>SETTINGS</code> also ignores <code>my_schema.settings</code>, but not
     * <code>SETTINGS_HISTORY</code>.
     *
     * <br><br>
     * The tables of the Spring Batch metadata are always ignored, even if they are not in <code>ignoredTables</code>. An
     * annotation on a test method replaces the one of the class or the global one, with its ignored tables.
     *
     * @return the names of the tables to ignore
     */
    String[] ignoredTables() default {};

}
