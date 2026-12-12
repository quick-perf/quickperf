/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.repository;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import org.quickperf.WorkingFolder;
import org.quickperf.repository.ObjectFileRepository;
import org.quickperf.sql.SqlExecutions;

import java.io.File;
import java.util.List;

class SqlFileRepository implements SqlRepository {

    private static final String SQL_FILE_NAME = "sql.ser";

    private final SqlMemoryRepository sqlMemoryRepository = new SqlMemoryRepository();

    private boolean flushed;

    private final ObjectFileRepository objectFileRepository = ObjectFileRepository.getInstance();

    @Override
    public void addQueryExecution(ExecutionInfo execInfo, List<QueryInfo> queries) {
        sqlMemoryRepository.addQueryExecution(execInfo, queries);
    }

    @Override
    public void flush(WorkingFolder workingFolder) {
        if(!flushed) {
            SqlExecutions executedQueries = sqlMemoryRepository.findExecutedQueries(workingFolder);
            if(!executedQueries.isEmpty()) {
                objectFileRepository.save(workingFolder, SQL_FILE_NAME, executedQueries);
            }
            flushed = true;
        }
    }

    @Override
    public SqlExecutions findExecutedQueries(WorkingFolder workingFolder) {
        SqlExecutions sqlExecutionsFromMemory = sqlMemoryRepository.findExecutedQueries(workingFolder);
        if(sqlExecutionsFromMemory.isEmpty()) {
            SqlExecutions sqlExecutionsFromFile = retrieveExecutedQueriesFromFile(workingFolder);
            sqlMemoryRepository.saveSqlExecutions(sqlExecutionsFromFile);
            return sqlExecutionsFromFile;
        }
        return sqlExecutionsFromMemory;
    }

    private SqlExecutions retrieveExecutedQueriesFromFile(WorkingFolder workingFolder) {
        if(!sqlFileExists(workingFolder)) {
            return SqlExecutions.NONE;
        }
        Object sqlExecutionsAsObject = objectFileRepository.find(workingFolder.getPath(), SQL_FILE_NAME);
        if(sqlExecutionsAsObject == null) {
            return SqlExecutions.NONE;
        }
        return (SqlExecutions) sqlExecutionsAsObject;
    }

    private boolean sqlFileExists(WorkingFolder workingFolder) {
        String workingFolderPath = workingFolder.getPath();
        File sqlFile = new File(workingFolderPath + File.separator + SQL_FILE_NAME);
        return sqlFile.exists();
    }

}
