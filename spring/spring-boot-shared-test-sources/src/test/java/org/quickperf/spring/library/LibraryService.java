/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.library;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LibraryService {

    private final AuthorRepository authorRepository;

    private final BookRepository bookRepository;

    private final BookOrderRepository orderRepository;

    LibraryService(AuthorRepository authorRepository, BookRepository bookRepository, BookOrderRepository orderRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
    }

    public void importBooks(List<Book> books) {
        for (Book book : books) {
            bookRepository.save(book);
        }
    }

    public void importBooksWithAFlushForEachBook(List<Book> books) {
        for (Book book : books) {
            bookRepository.saveAndFlush(book);
        }
    }

    public void importBooksWithTheirAuthor(List<Book> books) {
        for (Book book : books) {
            authorRepository.save(book.getAuthor());
            bookRepository.save(book);
        }
    }

    /** Two UPDATEs for each id. */
    public void returnBooksOneByOne(List<Long> ids) {
        for (Long id : ids) {
            bookRepository.markAsAvailable(id);
            orderRepository.close(id);
        }
    }

    /** Two UPDATEs, whatever the number of ids. */
    public void returnBooks(List<Long> ids) {
        bookRepository.markAllAsAvailable(ids);
        orderRepository.closeAll(ids);
    }

    public Long createOrder() {
        return orderRepository.save(new BookOrder()).getId();
    }

    /** Two UPDATEs of the same order, with an INSERT between. */
    public void payThenShipAnOrder(Long orderId) {
        changeStatus(orderId, "PAID");
        authorRepository.saveAndFlush(new Author("The sender"));
        changeStatus(orderId, "SHIPPED");
    }

    private void changeStatus(Long orderId, String status) {
        BookOrder order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(status);
        orderRepository.flush();
    }

}
