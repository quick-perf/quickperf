/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;


import java.io.*;

class ObjectOutputStreamBuilder {

    static final ObjectOutputStreamBuilder INSTANCE = new ObjectOutputStreamBuilder();

    static ObjectOutputStreamBuilder getInstance() {
        return INSTANCE;
    }

    private ObjectOutputStreamBuilder() {}

    ObjectOutputStream build(String workingFolderPath, String fileName) {

        File tempFile = buildTempFile(workingFolderPath, fileName);

        FileOutputStream fileOutputStream = buildFileOutputStream(tempFile);

        try {
            return new ObjectOutputStream(fileOutputStream);
        } catch (IOException ioe) {
            throw new IllegalStateException(ioe);
        }
    }

    private File buildTempFile(String workingFolder, String fileName) {
        String selectCountFilePath = workingFolder + File.separator + fileName;
        return new File(selectCountFilePath);
    }

    private FileOutputStream buildFileOutputStream(File tempFile) {
        try {
            return new FileOutputStream(tempFile);
        } catch (FileNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

}
