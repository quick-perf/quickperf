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

public interface BookOrderRepository extends JpaRepository<BookOrder, Long> {

    @Modifying
    @Query("update BookOrder o set o.status = 'CLOSED' where o.id = :id")
    void close(@Param("id") Long id);

    @Modifying
    @Query("update BookOrder o set o.status = 'CLOSED' where o.id in (:ids)")
    void closeAll(@Param("ids") Collection<Long> ids);

}
