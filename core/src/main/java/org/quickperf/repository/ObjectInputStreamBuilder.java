/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;

import java.io.*;

class ObjectInputStreamBuilder {

    static final ObjectInputStreamBuilder INSTANCE = new ObjectInputStreamBuilder();

    static ObjectInputStreamBuilder getInstance() {
        return INSTANCE;
    }

    public ObjectInputStream buildObjectInputStream(String workingFolderPath, String fileName) {

        File tempFile = buildTempFile(workingFolderPath, fileName);

        FileInputStream fileInputStream = buildFileInputStream(tempFile);

        try {
            return new ObjectInputStream(fileInputStream);
        } catch (IOException ioe) {
            throw new IllegalStateException(ioe);
        }
    }

    private File buildTempFile(String workingFolderPath, String fileName) {
        String filePath = workingFolderPath + File.separator + fileName;
        return new File(filePath);
    }

    private FileInputStream buildFileInputStream(File tempFile) {
        try {
            return new FileInputStream(tempFile);
        } catch (FileNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

}
