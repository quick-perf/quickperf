/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.hibernate.Session;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.sql.Book;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.config.MemoryDatabaseHibernateDialect;

import javax.persistence.Entity;
import javax.persistence.EntityManager;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.sql.Statement;
import java.util.List;
import java.util.Properties;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;
import static org.quickperf.sql.config.HibernateConfigBuilder.anHibernateConfig;

public class ExpectJdbcBatchingWithSmallerBatchesTest {

    private static final int BATCH_SIZE = 30;

    @Entity(name = "Author")
    public static class Author {

        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE)
        private Long id;

    }

    public abstract static class BooksAndAuthors extends SqlTestBase {

        @Override
        protected Properties getHibernateProperties() {
            String hibernateDialect = MemoryDatabaseHibernateDialect.INSTANCE.getHibernateDialect();
            return   anHibernateConfig()
                    .withBatchSize(BATCH_SIZE)
                    .build(hibernateDialect);
        }

        @Override
        Class<?>[] getPersistentClasses() {
            return new Class<?>[] {Book.class, Author.class};
        }

        void saveBooks(int numberOfBooks, EntityManager entityManager) {
            saveThenFlush(numberOfBooks, Book::new, entityManager);
        }

        void saveAuthors(int numberOfAuthors, EntityManager entityManager) {
            saveThenFlush(numberOfAuthors, Author::new, entityManager);
        }

        private void saveThenFlush(int numberOfEntities, Supplier<Object> newEntity, EntityManager entityManager) {
            for (int i = 0; i < numberOfEntities; i++) {
                entityManager.persist(newEntity.get());
            }
            entityManager.flush();
        }

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class SmallerBatchesAccepted extends BooksAndAuthors {

        // Batches of 30, 5, 30 and 10
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_35_books_then_40_authors() {
            executeInATransaction(entityManager -> {
                saveBooks(35, entityManager);
                saveAuthors(40, entityManager);
            });
        }

        // Batches of 30, 30, 30, 10 and 5
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_100_books_then_5_books() {
            executeInATransaction(entityManager -> {
                saveBooks(100, entityManager);
                saveBooks(5, entityManager);
            });
        }

        // Batches of 30, 30, 30, 10 and 7, 4 times
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_100_books_and_7_authors_4_times() {
            executeInATransaction(entityManager -> {
                for (int i = 0; i < 4; i++) {
                    saveBooks(100, entityManager);
                    saveAuthors(7, entityManager);
                }
            });
        }

        // A batch of 30, then 3 batches of 1 that change the same book: there is nothing to group
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_30_books_then_change_one_book_3_times() {
            executeInATransaction(entityManager -> {
                saveBooks(30, entityManager);
                Book book = entityManager.createQuery("SELECT b FROM Book b", Book.class).setMaxResults(1).getSingleResult();
                for (String title : new String[] {"Draft", "Reviewed", "Published"}) {
                    book.setTitle(title);
                    entityManager.flush();
                }
            });
        }

        // A batch of 30, then 3 batches of 5 that change the same books: there is nothing to group
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_30_books_then_change_the_same_5_books_3_times() {
            executeInATransaction(entityManager -> {
                saveBooks(30, entityManager);
                List<Book> books = entityManager.createQuery("SELECT b FROM Book b", Book.class).setMaxResults(5).getResultList();
                for (String title : new String[] {"Draft", "Reviewed", "Published"}) {
                    books.forEach(book -> book.setTitle(title));
                    entityManager.flush();
                }
            });
        }

        // Batches of 30 and 5, without a PreparedStatement
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_35_authors_with_a_jdbc_statement() {
            executeInATransaction(entityManager -> entityManager.unwrap(Session.class).doWork(connection -> {
                try (Statement statement = connection.createStatement()) {
                    for (int id = 1; id <= 35; id++) {
                        statement.addBatch("insert into Author (id) values (" + id + ")");
                        if (id % BATCH_SIZE == 0) {
                            statement.executeBatch();
                        }
                    }
                    statement.executeBatch();
                }
            }));
        }

        // In a new JVM, so that the SQL of these threads is not attributed to the tests running in parallel
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        public void save_10_books_per_thread_after_30_books() throws InterruptedException {
            executeInATransaction(entityManager -> saveBooks(30, entityManager));
            for (int i = 0; i < 3; i++) {
                Thread thread = new Thread(() -> executeInATransaction(entityManager -> saveBooks(10, entityManager)));
                thread.start();
                thread.join();
            }
        }

    }

    @Test public void
    should_pass_if_the_same_statement_is_not_sent_3_times_in_a_row_with_fewer_rows() {
        PrintableResult testResult = testResult(SmallerBatchesAccepted.class);
        assertThat(testResult.failureCount()).as(testResult.toString()).isZero();
    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class AuthorsSentOneByOne extends BooksAndAuthors {

        // A batch of 30, then 20 batches of 1
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_30_books_then_20_authors_one_by_one() {
            executeInATransaction(entityManager -> {
                saveBooks(30, entityManager);
                for (int i = 0; i < 20; i++) {
                    saveAuthors(1, entityManager);
                }
            });
        }

    }

    @Test public void
    should_fail_if_the_same_statement_is_sent_one_by_one_after_a_full_batch() {

        PrintableResult testResult = testResult(AuthorsSentOneByOne.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains(
                "[PERF] Expected batch size <30>, but the same statement was sent 20 times in a row with fewer rows: insert into");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class OtherBooksChangedEachTime extends BooksAndAuthors {

        // A batch of 30, then 3 batches of 5 that change other books each time
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_30_books_then_change_15_books_in_batches_of_5() {
            executeInATransaction(entityManager -> {
                saveBooks(30, entityManager);
                List<Book> books = entityManager.createQuery("SELECT b FROM Book b", Book.class).setMaxResults(15).getResultList();
                for (int i = 0; i < 15; i += 5) {
                    books.subList(i, i + 5).forEach(book -> book.setTitle("Published"));
                    entityManager.flush();
                }
            });
        }

    }

    @Test public void
    should_fail_if_the_same_update_changes_other_rows_in_smaller_batches() {

        PrintableResult testResult = testResult(OtherBooksChangedEachTime.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains(
                "[PERF] Expected batch size <30>, but the same statement was sent 3 times in a row with fewer rows: update");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class OtherAuthorsDeletedEachTimeWithAJdbcStatement extends BooksAndAuthors {

        // A batch of 30, then 3 batches of 2 where only the first author is the same
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_30_books_then_delete_authors_in_batches_of_2() {
            executeInATransaction(entityManager -> {
                saveBooks(30, entityManager);
                entityManager.unwrap(Session.class).doWork(connection -> {
                    try (Statement statement = connection.createStatement()) {
                        for (int id = 2; id <= 4; id++) {
                            statement.addBatch("delete from Author where id = 1");
                            statement.addBatch("delete from Author where id = " + id);
                            statement.executeBatch();
                        }
                    }
                });
            });
        }

    }

    @Test public void
    should_fail_if_a_jdbc_statement_changes_other_rows_in_smaller_batches() {

        PrintableResult testResult = testResult(OtherAuthorsDeletedEachTimeWithAJdbcStatement.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains(
                "[PERF] Expected batch size <30>, but the same statement was sent 3 times in a row with fewer rows: delete from Author");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class AuthorsSentInBatchesOf20InANewJvm extends BooksAndAuthors {

        // Batches of 30, 20, 20, 20 and 20
        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        public void save_30_books_then_80_authors_in_batches_of_20() {
            executeInATransaction(entityManager -> {
                saveBooks(30, entityManager);
                for (int i = 0; i < 4; i++) {
                    saveAuthors(20, entityManager);
                }
            });
        }

    }

    @Test public void
    should_fail_if_the_same_statement_is_sent_in_smaller_batches_in_a_new_jvm() {

        PrintableResult testResult = testResult(AuthorsSentInBatchesOf20InANewJvm.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString()).contains(
                "[PERF] Expected batch size <30>, but the same statement was sent 4 times in a row with fewer rows: insert into");

    }

    // https://github.com/quick-perf/quickperf/issues/132, with an expected batch size
    @RunWith(QuickPerfJUnitRunner.class)
    public static class OneBulkUpdateAfterBatches extends BooksAndAuthors {

        @Test
        @ExpectJdbcBatching(batchSize = BATCH_SIZE)
        public void save_then_rename_books() {
            executeInATransaction(entityManager -> {
                saveBooks(45, entityManager);
                entityManager.createQuery("UPDATE Book SET title = 'Newer book'").executeUpdate();
            });
        }

    }

    @Test public void
    should_fail_if_an_update_is_not_batched() {

        PrintableResult testResult = testResult(OneBulkUpdateAfterBatches.class);

        assertThat(testResult.failureCount()).isOne();
        assertThat(testResult.toString())
                .contains("[PERF] Expected batch size <30> but is <0>. Not batched:" + System.lineSeparator()
                        + "\t* update Book set title=")
                .doesNotContain("insert into Book");

    }

}
