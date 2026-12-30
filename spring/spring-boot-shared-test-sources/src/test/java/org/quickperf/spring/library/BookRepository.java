/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.library;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Modifying
    @Query("update Book b set b.available = true where b.id = :id")
    void markAsAvailable(@Param("id") Long id);

    @Modifying
    @Query("update Book b set b.available = true where b.id in (:ids)")
    void markAllAsAvailable(@Param("ids") Collection<Long> ids);

}
