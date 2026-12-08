/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.quickperf.quarkus.quarkustest.jpa.entity.Player;

// The repository pattern of Hibernate ORM with Panache, on the existing Player entity
@ApplicationScoped
public class PlayerRepository implements PanacheRepository<Player> {

}
