/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;

import org.quickperf.WorkingFolder;
import org.quickperf.issue.TestIssue;

import java.io.File;
import java.io.NotSerializableException;

public class TestIssueRepository {

    public static final TestIssueRepository INSTANCE = new TestIssueRepository();

    private final String fileName = "testIssue.ser";

    private final ObjectFileRepository objectFileRepository = ObjectFileRepository.INSTANCE;

    private TestIssueRepository() {}

    public void save(TestIssue testIssue, String workingFolderPath) {

        if(testIssue.isNone()) {
           return;
        }

        try {
            objectFileRepository.save(workingFolderPath, fileName, testIssue);
        } catch (IllegalStateException illegalStateException) {
            manageSavingIssue(testIssue, workingFolderPath, illegalStateException);
        }

    }

    private void manageSavingIssue(TestIssue testIssue, String workingFolderPath, IllegalStateException illegalStateException) {
        Throwable cause = illegalStateException.getCause();
        if (cause instanceof NotSerializableException) {
            TestIssue serializableTestIssue =
                    TestIssue.buildSerializableTestIssueFrom(testIssue);
            save(serializableTestIssue, workingFolderPath);
        } else {
            throw illegalStateException;
        }
    }

    public TestIssue findFrom(WorkingFolder workingFolder) {
        if(serializationFileExists(workingFolder)) {
            return (TestIssue) objectFileRepository.find(workingFolder.getPath(), fileName);
        }
        return TestIssue.NONE;
    }

    private boolean serializationFileExists(WorkingFolder workingFolder) {
        String filePath = workingFolder.getPath() + File.separator + fileName;
        File file = new File(filePath);
        return file.exists();
    }

}
