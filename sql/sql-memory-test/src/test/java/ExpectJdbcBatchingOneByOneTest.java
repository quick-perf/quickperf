/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.hibernate.dialect.MySQL57Dialect;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.sql.Book;
import org.quickperf.sql.annotation.AllowJdbcBatchingDisabled;
import org.quickperf.sql.annotation.ExpectInsert;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.annotation.ExpectUpdate;
import org.quickperf.sql.config.MemoryDatabaseHibernateDialect;

import javax.persistence.Entity;
import javax.persistence.EntityManager;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.PersistenceException;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.experimental.results.PrintableResult.testResult;
import static org.quickperf.sql.config.HibernateConfigBuilder.anHibernateConfig;

public class ExpectJdbcBatchingOneByOneTest {

    private static final int BATCH_SIZE = 30;

    public abstract static class SqlTestBaseWithBatchSize extends SqlTestBase {

        @Override
        protected Properties getHibernateProperties() {
            String hibernateDialect = MemoryDatabaseHibernateDialect.INSTANCE.getHibernateDialect();
            return   anHibernateConfig()
                    .withBatchSize(BATCH_SIZE)
                    .build(hibernateDialect);
        }

        void saveBooks(int numberOfBooks, EntityManager entityManager) {
            for (int i = 0; i < numberOfBooks; i++) {
                entityManager.persist(new Book());
            }
            entityManager.flush();
        }

        void saveBooksOneByOne(int numberOfBooks, EntityManager entityManager) {
            for (int i = 0; i < numberOfBooks; i++) {
                saveBooks(1, entityManager);
            }
        }

        void execute(String sql, EntityManager entityManager) {
            entityManager.createNativeQuery(sql).executeUpdate();
        }

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class LoopWithAFlushForEachBook extends SqlTestBaseWithBatchSize {

        @Test
        @ExpectJdbcBatching
        public void save_five_books() {
            executeInATransaction(entityManager -> saveBooksOneByOne(5, entityManager));
        }

    }

    @Test public void
    should_fail_if_the_same_insert_is_sent_one_by_one() {

        PrintableResult testResult = testResult(LoopWithAFlushForEachBook.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString())
                .contains("5 times: insert into Book")
                .contains("Is there a flush() or a transaction for each row?")
                // Without Spring Data JPA
                .doesNotContain("saveAndFlush()").doesNotContain("saveAll()")
                .doesNotContain("JDBC batching is disabled");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class LoopWithAFlushForEachBookInANewJvm extends SqlTestBaseWithBatchSize {

        @Test
        @ExpectJdbcBatching
        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        public void save_five_books() {
            executeInATransaction(entityManager -> saveBooksOneByOne(5, entityManager));
        }

    }

    @Test public void
    should_fail_if_the_same_insert_is_sent_one_by_one_in_a_new_jvm() {

        PrintableResult testResult = testResult(LoopWithAFlushForEachBookInANewJvm.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("5 times: insert into Book");

    }

    // https://github.com/quick-perf/quickperf/issues/132
    @RunWith(QuickPerfJUnitRunner.class)
    public static class OneBulkUpdate extends SqlTestBaseWithBatchSize {

        @Test
        @ExpectJdbcBatching
        public void save_then_rename_books() {
            executeInATransaction(entityManager -> {
                saveBooks(45, entityManager);
                execute("UPDATE Book SET title = 'Newer book'", entityManager);
            });
        }

    }

    @Test public void
    should_pass_with_one_bulk_update() {
        assertThat(testResult(OneBulkUpdate.class).failureCount()).isZero();
    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class LoopWithTwoDifferentUpdates extends SqlTestBaseWithBatchSize {

        @Test
        @ExpectJdbcBatching
        public void change_the_title_then_the_isbn_of_two_books() {
            executeInATransaction(entityManager -> {
                for (int id = 1; id <= 2; id++) {
                    execute("UPDATE Book SET title = 'A title' WHERE id = " + id, entityManager);
                    execute("UPDATE Book SET isbn = 'An isbn' WHERE id = " + id, entityManager);
                }
            });
        }

    }

    @Test public void
    should_fail_if_two_different_updates_alternate_in_a_transaction() {

        PrintableResult testResult = testResult(LoopWithTwoDifferentUpdates.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString())
                .contains("JDBC batching is disabled")
                .contains("2 times: UPDATE Book SET title = ? WHERE id = ?")
                .contains("2 times: UPDATE Book SET isbn = ? WHERE id = ?")
                .contains("One statement could change all the rows.");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class TwoUpdatesOfTheSameBook extends SqlTestBaseWithBatchSize {

        @Test
        @ExpectJdbcBatching
        public void change_the_title_of_the_same_book_twice() {
            executeInATransaction(entityManager -> {
                execute("UPDATE Book SET title = 'First title' WHERE id = 1", entityManager);
                execute("UPDATE Book SET title = 'Second title' WHERE id = 1", entityManager);
            });
        }

    }

    @Test public void
    should_pass_with_two_updates_of_the_same_row() {
        assertThat(testResult(TwoUpdatesOfTheSameBook.class).failureCount()).isZero();
    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class InsertRefusedByTheDatabase extends SqlTestBaseWithBatchSize {

        private static final String INSERT = "INSERT INTO Book (id, isbn) VALUES (1200, '978-0441172719')";

        @Test
        @ExpectInsert(2)
        @ExpectJdbcBatching
        public void save_the_same_book_twice() {
            executeInATransaction(entityManager -> execute(INSERT, entityManager));
            assertThatThrownBy(() -> executeInATransaction(entityManager -> execute(INSERT, entityManager)))
                    .isInstanceOf(PersistenceException.class);
        }

    }

    @Test public void
    should_pass_if_the_database_refuses_the_second_insert() {
        assertThat(testResult(InsertRefusedByTheDatabase.class).failureCount()).isZero();
    }

    @ExpectJdbcBatching
    @RunWith(QuickPerfJUnitRunner.class)
    public static class LoopAccepted extends SqlTestBaseWithBatchSize {

        @Test
        @ExpectInsert(2)
        @AllowJdbcBatchingDisabled(comment = "Each flush is needed")
        public void save_two_books() {
            executeInATransaction(entityManager -> saveBooksOneByOne(2, entityManager));
        }

        @Test
        @ExpectJdbcBatching(ignoredTables = "book")
        public void save_two_books_in_an_ignored_table() {
            executeInATransaction(entityManager -> saveBooksOneByOne(2, entityManager));
        }

    }

    @Test public void
    should_pass_if_the_statements_are_accepted() {
        assertThat(testResult(LoopAccepted.class).failureCount()).isZero();
    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class SeveralThreads extends SqlTestBaseWithBatchSize {

        // In a new JVM, so that the SQL of these threads is not attributed to the tests running in parallel
        @Test
        @ExpectInsert(5)
        @ExpectJdbcBatching
        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        public void save_one_book_per_thread() throws InterruptedException {
            for (int i = 0; i < 5; i++) {
                Thread thread = new Thread(() -> executeInATransaction(entityManager -> saveBooks(1, entityManager)));
                thread.start();
                thread.join();
            }
        }

    }

    @Test public void
    should_pass_if_several_threads_each_send_one_insert() {
        PrintableResult testResult = testResult(SeveralThreads.class);
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();
    }

    // Without sequences, Hibernate keeps the next ids in the hibernate_sequence table
    public static class MySqlDialectOnH2 extends MySQL57Dialect {

        @Override
        public String getTableTypeString() {
            // H2 does not know the "engine=InnoDB" of MySQL
            return "";
        }

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class NextIdsInATable extends SqlTestBaseWithBatchSize {

        @Override
        protected Properties getHibernateProperties() {
            return   anHibernateConfig()
                    .withBatchSize(BATCH_SIZE)
                    .build(MySqlDialectOnH2.class.getName());
        }

        @Test
        @ExpectUpdate(1)
        @ExpectJdbcBatching
        public void save_one_book() {
            executeInATransaction(entityManager -> saveBooks(1, entityManager));
        }

        // One UPDATE of hibernate_sequence for each book
        @Test
        @ExpectUpdate(60)
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_60_books() {
            executeInATransaction(entityManager -> saveBooks(60, entityManager));
        }

    }

    @Test public void
    should_ignore_the_table_where_hibernate_keeps_the_next_ids() {
        PrintableResult testResult = testResult(NextIdsInATable.class);
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();
    }

    @Entity(name = "Payment")
    @Inheritance(strategy = InheritanceType.SINGLE_TABLE)
    public abstract static class Payment {

        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE)
        private Long id;

        private int amount;

    }

    @Entity(name = "CardPayment")
    public static class CardPayment extends Payment { }

    @Entity(name = "CashPayment")
    public static class CashPayment extends Payment { }

    public abstract static class Payments extends SqlTestBaseWithBatchSize {

        @Override
        Class<?>[] getPersistentClasses() {
            return new Class<?>[] {Payment.class, CardPayment.class, CashPayment.class};
        }

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class TwoTypesInTheSameTable extends Payments {

        // values (?, 'CardPayment', ?), then values (?, 'CashPayment', ?): a batch cannot hold both
        @Test
        @ExpectInsert(2)
        @ExpectJdbcBatching
        public void save_a_card_payment_and_a_cash_payment() {
            executeInATransaction(entityManager -> {
                entityManager.persist(new CardPayment());
                entityManager.persist(new CashPayment());
            });
        }

    }

    @Test public void
    should_pass_if_the_inserts_save_two_types_in_the_same_table() {
        PrintableResult testResult = testResult(TwoTypesInTheSameTable.class);
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();
    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class LoopWithOneTypeInTheTable extends Payments {

        @Test
        @ExpectJdbcBatching
        public void save_two_card_payments() {
            executeInATransaction(entityManager -> {
                entityManager.persist(new CardPayment());
                entityManager.flush();
                entityManager.persist(new CardPayment());
            });
        }

    }

    @Test public void
    should_fail_if_the_inserts_of_one_type_are_sent_one_by_one() {
        PrintableResult testResult = testResult(LoopWithOneTypeInTheTable.class);
        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains("2 times: insert into Payment (amount, DTYPE, id) values (?, 'CardPayment', ?)");
    }

}
