/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.jdbcbatching;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quickperf.spring.library.Book;
import org.quickperf.spring.library.BookRepository;
import org.quickperf.spring.library.LibraryApplication;
import org.quickperf.spring.library.LibraryService;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectInsert;
import org.quickperf.sql.annotation.ExpectJdbcBatching;
import org.quickperf.sql.annotation.ExpectUpdate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = LibraryApplication.class, properties = {
        LibraryApplication.OWN_DATABASE, LibraryApplication.NO_IMPORT_SQL, LibraryApplication.BATCH_SIZE_OF_30})
public class StatementsWithNothingToGroup {

    @Autowired
    private LibraryService library;

    @Autowired
    private BookRepository bookRepository;

    private Long orderId;

    @BeforeEach
    void createAnOrder() {
        orderId = library.createOrder();
    }

    @ExpectUpdate(2)
    @ExpectJdbcBatching
    @Test
    void should_pay_then_ship_an_order() {
        library.payThenShipAnOrder(orderId);
    }

    @ExpectInsert(2)
    @ExpectJdbcBatching
    @Test
    void should_refuse_the_same_isbn() {
        bookRepository.save(new Book("Dune", "978-0441172719"));

        assertThatThrownBy(() -> bookRepository.save(new Book("Dune", "978-0441172719")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

}
