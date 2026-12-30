/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.library;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class BookOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    private String status = "NEW";

    // Hibernate adds the version to the WHERE clause of each UPDATE, and changes it
    @Version
    private int version;

    public Long getId() {
        return id;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
