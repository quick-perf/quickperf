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
 * The <code>ExpectJdbcBatching</code> annotation verifies that the insert, update and delete statements that can be
 * grouped are not sent to the database one by one.
 *
 * <br><br>
 * A statement is sent one by one if it is not batched, or if its JDBC batch holds one row only. The test fails if the
 * same insert, update or delete is sent one by one 2 times or more:
 * <ul>
 * <li>in a row, even in different transactions,</li>
 * <li>or in the same transaction, even with other statements between.</li>
 * </ul>
 * A batch of 2 rows or more of this statement starts the count again. The statements are counted per thread.
 *
 * <br><br>
 * What does not count:
 * <ul>
 * <li>an update or a delete of the same rows again, for example an order that is paid, then shipped,</li>
 * <li>the same statement in another web request (Spring MVC or Quarkus REST),</li>
 * <li>a statement that the database refuses,</li>
 * <li>an insert of another entity type in the same table (<code>SINGLE_TABLE</code> inheritance), because a batch cannot
 * hold both,</li>
 * <li>the statements on the tables of the Spring Batch metadata, such as <code>BATCH_STEP_EXECUTION</code>,</li>
 * <li>the statements on the tables where Hibernate keeps the next ids (with a <code>next_val</code>,
 * <code>sequence_next_hi_value</code> or <code>next_hi</code> column),</li>
 * <li>the statements on the tables given by {@link #ignoredTables()}.</li>
 * </ul>
 *
 * <br><br>
 * <h3>Example:</h3>
 * <pre>
 *      <b>&#064;ExpectJdbcBatching</b>
 *      public void should_import_books() {
 *          <code>..</code>
 *      }
 * </pre>
 * This test fails if the import sends one insert per book, for example with a <code>saveAndFlush()</code> in a loop.
 *
 * <br><br>
 * <h3>How to group the statements:</h3>
 * With Hibernate, set <code>hibernate.jdbc.batch_size</code>. Set also <code>hibernate.order_inserts</code> and
 * <code>hibernate.order_updates</code> to <code>true</code>: a JDBC batch holds a single SQL statement, so without them,
 * the inserts or the updates that alternate between two tables are sent in batches of one row. The inserts of the rows
 * of a collection, such as a <code>&#064;ManyToMany</code> or an <code>&#064;ElementCollection</code>, need
 * <code>hibernate.order_updates</code>.
 *
 * <br><br>
 * <h3>If the statements cannot be grouped:</h3>
 * Add {@link AllowJdbcBatchingDisabled} to the test. {@link ExpectInsert}, {@link ExpectUpdate} and
 * {@link ExpectDelete} can still check the number of statements.
 *
 * <br><br>
 * <h3>Rows prepared before the test:</h3>
 * In a transactional test, Hibernate can send the rows saved in a <code>&#064;BeforeEach</code> method late, during the
 * test method: they then count. A <code>flush()</code> at the end of the <code>&#064;BeforeEach</code> method sends them
 * before the test method starts.
 *
 * <br><br>
 * <h3>Note:</h3>
 * You may sometimes think that you are using JDBC batching, but in fact, you are not:
 * <ul>
 * <li>
 * <a href="https://abramsm.wordpress.com/2008/04/23/hibernate-batch-processing-why-you-may-not-be-using-it-even-if-you-think-you-are/"><i>Hibernate
 * batch processing why you may not be using it even if you think you are</i></a>
 * </li>
 * <li>
 * <a href="https://stackoverflow.com/questions/27697810/hibernate-disabled-insert-batching-when-using-an-identity-identifier"><i>Hibernate disabled insert batching when using an identity identifier</i></a>
 * </li>
 * </ul>
 *
 * @see AllowJdbcBatchingDisabled
 * @see <a href="https://blog.jooq.org/2017/12/18/the-cost-of-jdbc-server-roundtrips/"><i>The cost of JDBC Server roundtrips.</i></a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectJdbcBatching {

    /**
     * Specifies a <code>batchSize</code> (integer) to check the size of the JDBC batches. For example, with
     * <code>&#064;ExpectJdbcBatching(batchSize = 30)</code>, the test fails if:
     * <ul>
     * <li>an insert, update or delete is not batched,</li>
     * <li>the largest batch does not have 30 rows,</li>
     * <li>or the same statement is sent 3 times in a row with fewer than 30 rows.</li>
     * </ul>
     * So a batch can be smaller, for example the last one: 35 books, then 40 authors, are sent in batches of 30, 5, 30
     * and 10. An update or a delete of the same rows again, and the same statement in another web request, do not count
     * in these 3 times.
     *
     * <br><br>
     * A zero batch size means that JDBC batching is <b><u>disabled</u></b>. With no given batch size value, the
     * annotation does not check the size of the batches, but it still checks that the same statement is not sent one by
     * one.
     *
     * @return the expected batch size
     */
    int batchSize() default -1;

    /**
     * Specifies the names of the tables to ignore, in addition to the ones of the Spring Batch metadata and of the next
     * ids of Hibernate.
     *
     * <br><br>
     * The name is the one of the table in the SQL statements, not the one of the entity. The case is ignored and the
     * schema is optional: <code>SETTINGS</code> also ignores <code>my_schema.settings</code>, but not
     * <code>SETTINGS_HISTORY</code>.
     *
     * <br><br>
     * To ignore them in all the tests, use {@link SqlAnnotationBuilder#expectJdbcBatching(String...)} or
     * {@link SqlAnnotationBuilder#expectJdbcBatching(int, String...)} in the global annotations. An
     * <code>&#064;ExpectJdbcBatching</code> on a test or a class replaces the global one, so it has to repeat
     * <code>ignoredTables</code>.
     *
     * @return the names of the tables to ignore
     */
    String[] ignoredTables() default {};

}
