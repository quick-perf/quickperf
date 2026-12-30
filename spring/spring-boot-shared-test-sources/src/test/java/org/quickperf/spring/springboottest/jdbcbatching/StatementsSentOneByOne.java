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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

/** Hibernate batches the statements, but each batch holds one row. */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = LibraryApplication.class, properties = {
        LibraryApplication.OWN_DATABASE, LibraryApplication.NO_IMPORT_SQL, LibraryApplication.BATCH_SIZE_OF_30})
public class StatementsSentOneByOne {

    @Autowired
    private LibraryService library;

    @Autowired
    private BookRepository bookRepository;

    @ExpectJdbcBatching
    @Test
    void should_import_five_books_with_a_flush_for_each_book() {
        library.importBooksWithAFlushForEachBook(List.of(
                new Book("Dune"), new Book("Foundation"), new Book("Hyperion"), new Book("Solaris"), new Book("Ubik")));
    }

    @ExpectJdbcBatching
    @Test
    void should_save_three_books_in_three_transactions() {
        bookRepository.save(new Book("Dune"));
        bookRepository.save(new Book("Foundation"));
        bookRepository.save(new Book("Hyperion"));
    }

    @ExpectJdbcBatching
    @Test
    void should_import_two_books_with_their_author() {
        library.importBooksWithTheirAuthor(List.of(
                new Book("Dune", new Author("Frank Herbert")), new Book("Foundation", new Author("Isaac Asimov"))));
    }

}
