/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.jdbcbatching;

import org.junit.jupiter.api.Test;
import org.quickperf.spring.library.Author;
import org.quickperf.spring.library.Book;
import org.quickperf.spring.library.BookRepository;
import org.quickperf.spring.library.LibraryApplication;
import org.quickperf.spring.library.LibraryService;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.annotation.ExpectUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/** The corrections of StatementsSentOneByOne and of StatementsSentOneByOneWithoutBatchSize. */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = LibraryApplication.class, properties = {
        LibraryApplication.OWN_DATABASE, LibraryApplication.NO_IMPORT_SQL, LibraryApplication.BATCH_SIZE_OF_30
      , LibraryApplication.ORDER_INSERTS})
public class GroupedStatements {

    @Autowired
    private LibraryService library;

    @Autowired
    private BookRepository bookRepository;

    @ExpectJdbcBatching
    @Test
    void should_import_two_books() {
        library.importBooks(List.of(new Book("Dune"), new Book("Foundation")));
    }

    @ExpectJdbcBatching
    @Test
    void should_save_three_books_in_one_transaction() {
        bookRepository.saveAll(List.of(new Book("Dune"), new Book("Foundation"), new Book("Hyperion")));
    }

    @ExpectJdbcBatching
    @Test
    void should_import_two_books_with_their_author() {
        library.importBooksWithTheirAuthor(List.of(
                new Book("Dune", new Author("Frank Herbert")), new Book("Foundation", new Author("Isaac Asimov"))));
    }

    @ExpectUpdate(2)
    @ExpectJdbcBatching
    @Test
    void should_return_two_books() {
        library.returnBooks(List.of(1L, 2L));
    }

}
