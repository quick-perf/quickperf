/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;

public interface LongRepository {

    void save(long longToSave, String workingFolderPath, String fileName);

    Long find(String workingFolderPath, String fileName);

}
