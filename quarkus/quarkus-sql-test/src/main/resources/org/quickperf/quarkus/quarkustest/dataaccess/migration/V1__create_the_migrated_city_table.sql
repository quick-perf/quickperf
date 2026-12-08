--
-- SPDX-License-Identifier: Apache-2.0
-- Copyright 2019-present the original author or authors.
--

-- Executed by Flyway at startup, on the named data source "other" only (see application.properties and
-- FlywayAtStartupTest)
create table migrated_city (id bigint primary key, name varchar(100));
insert into migrated_city (id, name) values (1, 'City 1');
insert into migrated_city (id, name) values (2, 'City 2');
