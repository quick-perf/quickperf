/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testlauncher;

import org.quickperf.WorkingFolder;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class MainClassArguments {

    private final String className;

    private final String methodName;

    private final String workingFolderPath;

    private MainClassArguments(String className, String methodName, String workingFolderPath) {
        this.className = className;
        this.methodName = methodName;
        this.workingFolderPath = workingFolderPath;
    }

    public String getClassName() {
        return className;
    }

    public String getMethodName() {
        return methodName;
    }

    public String getWorkingFolderPath() {
        return workingFolderPath;
    }

    public static MainClassArguments buildFrom(Class<?> testClass
                                             , Method testMethod
                                             , WorkingFolder workingFolder) {
        String className = testClass.getName();
        String methodName = testMethod.getName();
        String workingFolderPath = workingFolder.getPath();
        return new MainClassArguments(className, methodName, workingFolderPath);
    }

    public static MainClassArguments buildFromMainArguments(String... args) {
        String className = args[0];
        String methodName = args[1];
        String workingFolderPath = args[2];
        return new MainClassArguments(className, methodName, workingFolderPath);
    }

    public List<String> buildMainClassArgumentsForJvmCommand() {
        List<String> arguments = new ArrayList<>(3);
        arguments.add(className);
        arguments.add(methodName);
        arguments.add(workingFolderPath);
        return arguments;
    }

}
