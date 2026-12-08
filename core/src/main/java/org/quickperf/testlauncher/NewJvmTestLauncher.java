/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testlauncher;

import org.quickperf.SystemProperties;
import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;
import org.quickperf.issue.JvmIssue;
import org.quickperf.issue.TestIssue;
import org.quickperf.issue.JvmOrTestIssue;
import org.quickperf.repository.TestIssueRepository;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

public class NewJvmTestLauncher {

    public static final NewJvmTestLauncher INSTANCE = new NewJvmTestLauncher();

    private final TestIssueRepository testIssueRepository = TestIssueRepository.INSTANCE;

    private NewJvmTestLauncher() { }

    public JvmOrTestIssue executeTestMethodInNewJvm(Class<?> testClass
                                                             , Method testMethod
                                                             , TestExecutionContext testExecutionContext
                                                             , Class<?> mainClassToLaunchTestInANewJvm) {

        JvmIssue jvmIssue = executeTestInNewJvm(testClass
                                              , testMethod
                                              , testExecutionContext
                                              , mainClassToLaunchTestInANewJvm);
        if (!jvmIssue.isNone()) {
            return JvmOrTestIssue.buildFrom(jvmIssue);
        }

        WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
        TestIssue testIssue = testIssueRepository.findFrom(workingFolder);

        return JvmOrTestIssue.buildFrom(testIssue);

    }

    private JvmIssue executeTestInNewJvm(Class<?> testClass
                                       , Method testMethod
                                       , TestExecutionContext testExecutionContext
                                       , Class<?> mainClassToLaunchTestInANewJvm) {

        WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
        MainClassArguments mainClassArguments = MainClassArguments.buildFrom(testClass, testMethod, workingFolder);

        AllJvmOptions jvmOptions = testExecutionContext.getJvmOptions();

        List<String> jvmOptionsAsStrings = jvmOptions.asStrings(workingFolder);

        try {
            List<String> jvmCommand = buildCommand( mainClassArguments
                                                  , jvmOptionsAsStrings
                                                  , workingFolder.getPath()
                                                  , mainClassToLaunchTestInANewJvm);
            return execute(jvmCommand);
        } catch (IOException e) {
            return JvmIssue.buildFrom(e);
        }

    }

    //Large class path (more then 2K): fixed in ClassPathUtil using class path jar with manifest
    private List<String> buildCommand(MainClassArguments mainClassArguments
                                    , List<String> jvmOptionsAsStrings
                                    , String workingFolderPath
                                    , Class<?> mainClassToLaunchTest) throws IOException {
        List<String> command = new ArrayList<>();
        command.add(retrieveJavaExePath());
        command.addAll(jvmOptionsAsStrings);
        command.add(SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM
                                    .buildForJvm("true")
                   );
        command.add(SystemProperties.WORKING_FOLDER
                                    .buildForJvm(workingFolderPath)
                   );
        command.add("-cp");
        command.add(ClassPathUtil.retrieveCurrentClassPath(workingFolderPath));
        command.add(mainClassToLaunchTest.getCanonicalName());
        List<String> mainClassArgumentsAsStringList = mainClassArguments.buildMainClassArgumentsForJvmCommand();
        command.addAll(mainClassArgumentsAsStringList);
        return command;
    }

    private String retrieveJavaExePath() {
        String javaHomeDirectoryPath = System.getProperty("java.home");
        return    javaHomeDirectoryPath
                + File.separator + "bin"
                + File.separator + "java";
    }

    private static void copy(InputStream inputStream, Writer writer) throws IOException {
        Reader reader = new InputStreamReader(inputStream, Charset.defaultCharset());
        char[] buffer = new char[4096];
        int read;
        while ((read = reader.read(buffer)) != -1) {
            writer.write(buffer, 0, read);
        }
    }

    private JvmIssue execute(List<String> cmd) {

        try {
            final Process process = new ProcessBuilder(cmd).start();

            final StringWriter messageWriter = new StringWriter();
            final StringWriter errorWriter = new StringWriter();

            Thread outDrainer = new Thread(new Runnable() {
                public void run() {
                    try {
                        copy(process.getInputStream(), messageWriter);
                    } catch (IOException e) {
                    }
                }
            });

            Thread errorDrainer = new Thread(new Runnable() {
                public void run() {
                    try {
                        copy(process.getErrorStream(), errorWriter);
                    } catch (IOException e) {
                    }
                }
            });

            outDrainer.start();
            errorDrainer.start();

            int err = process.waitFor();

            outDrainer.join();
            errorDrainer.join();

            if (err != 0) {
                String errorMessage = errorWriter.toString();
                if(errorMessage.isEmpty()) {
                    errorMessage = messageWriter.toString();
                }
                return JvmIssue.buildFrom(errorMessage);
            }

            String message = messageWriter.toString();
            if(!message.isEmpty()) {
                System.out.println(message);
            }

            return JvmIssue.NONE;

        } catch (IOException | InterruptedException e) {
            return JvmIssue.buildFrom(e);
        }

    }

}
