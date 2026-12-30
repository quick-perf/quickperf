/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.jdbcbatching;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.quickperf.spring.library.Book;
import org.quickperf.spring.library.LibraryApplication;
import org.quickperf.spring.library.LibraryService;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.mockito.Mockito.mock;

/** Hibernate does not batch the statements: hibernate.jdbc.batch_size is not set. */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = LibraryApplication.class, properties = {
        LibraryApplication.OWN_DATABASE, LibraryApplication.NO_IMPORT_SQL})
public class StatementsSentOneByOneWithoutBatchSize {

    @Autowired
    private LibraryService library;

    @ExpectJdbcBatching
    @Test
    void should_import_two_books() {
        library.importBooks(List.of(new Book("Dune"), new Book("Foundation")));
    }

    // The mock does not keep the attributes of the request
    @ExpectJdbcBatching
    @Test
    void should_import_four_books_with_a_mock_of_the_request() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mock(HttpServletRequest.class)));
        try {
            library.importBooks(List.of(new Book("Dune"), new Book("Foundation"), new Book("Hyperion"), new Book("Ubik")));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @ExpectJdbcBatching
    @Test
    void should_return_two_books_one_by_one() {
        library.returnBooksOneByOne(List.of(1L, 2L));
    }

}
