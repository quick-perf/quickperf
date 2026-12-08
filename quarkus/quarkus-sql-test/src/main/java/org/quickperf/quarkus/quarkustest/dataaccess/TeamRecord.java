/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// The active record pattern of Hibernate ORM with Panache, on the existing team table. PanacheEntityBase and not
// PanacheEntity: the identifier of the table is not generated
@Entity(name = "TeamRecord")
@Table(name = "team")
public class TeamRecord extends PanacheEntityBase {

    @Id
    public Long id;

    public String name;

}
