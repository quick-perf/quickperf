/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class IgnoredStatementsTest {

    private final IgnoredStatements ignoredStatements = new IgnoredStatements();

    @Test public void
    should_ignore_the_tables_of_spring_batch() {
        assertThat(ignoredStatements.contain("UPDATE BATCH_STEP_EXECUTION set STATUS = ? where STEP_EXECUTION_ID = ?")).isTrue();
        assertThat(ignoredStatements.contain("insert into batch_job_instance(JOB_INSTANCE_ID) values (?)")).isTrue();
        assertThat(ignoredStatements.contain("/* a comment */ delete from \"app\".\"BATCH_JOB_EXECUTION\" where JOB_EXECUTION_ID = ?")).isTrue();
        // On SQL Server
        assertThat(ignoredStatements.contain("delete top(100) from [my-db].[dbo].[BATCH_JOB_EXECUTION] where CREATE_TIME < ?")).isTrue();
        // On MySQL
        assertThat(ignoredStatements.contain("UPDATE `app`.`BATCH_JOB_SEQ` SET ID = LAST_INSERT_ID(ID + 1) LIMIT 1")).isTrue();
    }

    @Test public void
    should_ignore_the_tables_where_hibernate_keeps_the_next_ids() {
        assertThat(ignoredStatements.contain("update Book_SEQ set next_val=? where next_val=?")).isTrue();
        assertThat(ignoredStatements.contain("insert into hibernate_sequences(sequence_name, next_val) values ('Book', 0)")).isTrue();
        assertThat(ignoredStatements.contain("update `Book_SEQ` set `next_val`=? where `next_val`=?")).isTrue();
        // The oldest generators
        assertThat(ignoredStatements.contain("update hibernate_sequences set sequence_next_hi_value = ? where sequence_name = 'Book'")).isTrue();
        assertThat(ignoredStatements.contain("update hibernate_unique_key set next_hi = ? where next_hi = ?")).isTrue();
    }

    @Test public void
    should_not_ignore_the_other_tables() {
        assertThat(ignoredStatements.contain("insert into Book (title) values ('BATCH_JOB_1, next_val')")).isFalse();
        assertThat(ignoredStatements.contain("insert into BATCH_OF_BREAD (id) values (?)")).isFalse();
        // An application table that refers to the tables of Spring Batch
        assertThat(ignoredStatements.contain("insert into Import (BATCH_JOB_EXECUTION_ID) values (?)")).isFalse();
        assertThat(ignoredStatements.contain("update Book set pages=(select count(*) from Page) where id=?")).isFalse();
        // A statement whose table is not found
        assertThat(ignoredStatements.contain("with old as (select id from Book) delete from Book where id in (select id from old)")).isFalse();
    }

    @Test public void
    should_ignore_the_tables_of_spring_batch_with_another_prefix_that_ends_with_batch() {
        assertThat(ignoredStatements.contain("update ORDERS_BATCH_STEP_EXECUTION set STATUS = ?")).isTrue();
        // An application table that starts as the ones of Spring Batch
        assertThat(ignoredStatements.contain("insert into BATCH_JOB_REQUEST (ID) values (?)")).isFalse();
    }

    // The tables that the scripts of Spring Batch 5 and 6 create for MySQL, among the other databases
    @Test public void
    should_ignore_all_the_tables_of_spring_batch() {
        for (String table : new String[] {"BATCH_JOB_INSTANCE", "BATCH_JOB_EXECUTION", "BATCH_JOB_EXECUTION_PARAMS"
                                        , "BATCH_JOB_EXECUTION_CONTEXT", "BATCH_STEP_EXECUTION", "BATCH_STEP_EXECUTION_CONTEXT"
                                        , "BATCH_JOB_SEQ", "BATCH_JOB_INSTANCE_SEQ", "BATCH_JOB_EXECUTION_SEQ", "BATCH_STEP_EXECUTION_SEQ"}) {
            assertThat(ignoredStatements.contain("update " + table + " set A = ?")).as(table).isTrue();
        }
    }

    @Test public void
    should_ignore_the_tables_given_by_the_test() {
        IgnoredStatements settingsAndBook = new IgnoredStatements("SETTINGS", "Book");
        assertThat(settingsAndBook.contain("update settings set VALUE = ?")).isTrue();
        assertThat(settingsAndBook.contain("insert into BOOK (id) values (?)")).isTrue();
        // The whole name has to match
        assertThat(settingsAndBook.contain("update SETTINGS_HISTORY set VALUE = ?")).isFalse();
        assertThat(settingsAndBook.contain("update MY_SETTINGS set VALUE = ?")).isFalse();
        // Not a pattern
        assertThat(new IgnoredStatements("SETTINGS.*").contain("update SETTINGS set VALUE = ?")).isFalse();
        // The tables of Spring Batch are still ignored
        assertThat(settingsAndBook.contain("update BATCH_STEP_EXECUTION set STATUS = ?")).isTrue();
        // A name with accents or marks that are not letters for Java
        assertThat(new IgnoredStatements("cafe\u0301").contain("insert into cafe\u0301 (id) values (?)")).isTrue();
    }

    @Test public void
    should_find_the_schema_optional() {
        IgnoredStatements withoutSchema = new IgnoredStatements("SETTINGS");
        assertThat(withoutSchema.contain("update my_schema.settings set VALUE = ?")).isTrue();
        assertThat(withoutSchema.contain("delete from \"my_schema\".\"settings\" where ID = ?")).isTrue();

        IgnoredStatements withSchema = new IgnoredStatements("app.settings");
        assertThat(withSchema.contain("update APP.SETTINGS set VALUE = ?")).isTrue();
        assertThat(withSchema.contain("insert into [my-db].[app].[settings] (ID) values (?)")).isTrue();
        assertThat(withSchema.contain("delete from app.settings where ID = ?")).isTrue();
        // Sent by Hibernate on SQL Server
        assertThat(withSchema.contain("update s1_0 set VALUE = ? from app.settings s1_0 where s1_0.ID = ?")).isTrue();
        assertThat(withSchema.contain("update other.settings set VALUE = ?")).isFalse();
        assertThat(withSchema.contain("update settings set VALUE = ?")).isFalse();
        assertThat(withSchema.contain("update my_app.settings set VALUE = ?")).isFalse();
    }

    @Test public void
    should_find_the_table_of_an_alias() {
        IgnoredStatements ignoringAppBook = new IgnoredStatements("APP_BOOK");
        // Sent by Hibernate on MySQL and SQL Server
        assertThat(ignoringAppBook.contain("delete b1_0 from APP_BOOK b1_0 where b1_0.id=?")).isTrue();
        assertThat(ignoringAppBook.contain("delete b1_0 from Book b1_0 where b1_0.id=?")).isFalse();
        assertThat(ignoringAppBook.contain("delete APP_BOOK.* from APP_BOOK where id=?")).isTrue();
        assertThat(ignoringAppBook.contain("delete Book where id in (select id from APP_BOOK)")).isFalse();
        // Sent by Hibernate on SQL Server
        assertThat(ignoringAppBook.contain("update b1_0 set title='x' from APP_BOOK b1_0 where b1_0.id=?")).isTrue();
        assertThat(ignoringAppBook.contain("update b1_0 set title='x' from app.APP_BOOK b1_0 where b1_0.id=?")).isTrue();
        assertThat(ignoringAppBook.contain("update Book set title=a.title from APP_BOOK a where a.id=?")).isFalse();
    }

}
