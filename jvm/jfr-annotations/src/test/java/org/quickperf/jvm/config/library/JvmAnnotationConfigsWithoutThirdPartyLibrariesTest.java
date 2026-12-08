/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.config.library;

import org.junit.Test;
import org.quickperf.AnnotationsExtractor;
import org.quickperf.WorkingFolder;
import org.quickperf.config.library.QuickPerfConfigLoader;
import org.quickperf.config.library.QuickPerfConfigsLoader;
import org.quickperf.config.library.SetOfAnnotationConfigs;
import org.quickperf.jvm.JVM;
import org.quickperf.jvm.allocation.AllocationUnit;
import org.quickperf.jvm.annotations.EnableGcLogging;
import org.quickperf.jvm.annotations.ExpectMaxHeapAllocation;
import org.quickperf.jvm.annotations.ExpectMaxRSS;
import org.quickperf.jvm.annotations.ExpectNoHeapAllocation;
import org.quickperf.jvm.annotations.HeapSize;
import org.quickperf.jvm.annotations.JvmOptions;
import org.quickperf.jvm.annotations.MeasureHeapAllocation;
import org.quickperf.jvm.annotations.MeasureRSS;
import org.quickperf.jvm.annotations.UseGC;
import org.quickperf.jvm.annotations.Xms;
import org.quickperf.jvm.annotations.Xmx;
import org.quickperf.jvm.gc.GC;
import org.quickperf.jvm.jfr.annotation.ExpectNoJvmIssue;
import org.quickperf.jvm.jfr.annotation.ProfileJvm;
import org.quickperf.jvm.jfr.annotation.ProfileQuickPerfInTestJvm;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * QuickPerf loads the configurations of every annotation library of the class path for every test, even for a test
 * having only SQL annotations. With mvn quarkus:test, the class loader of QuickPerf sees the QuickPerf artifacts, but not
 * the third-party libraries used by the JVM and JFR annotations: JDK Mission Control (JMC) with its dependencies OWASP
 * Encoder and LZ4 Java, jsoup, and Commons IO. This test loads the configurations of these annotations, and gets their
 * JVM options, without these libraries.
 */
public class JvmAnnotationConfigsWithoutThirdPartyLibrariesTest {

    // A class of each third-party library
    private static final List<String> CLASSES_OF_THE_THIRD_PARTY_LIBRARIES = Arrays.asList(
              "org.openjdk.jmc.common.item.IItemCollection"
            , "org.openjdk.jmc.flightrecorder.JfrLoaderToolkit"
            , "org.openjdk.jmc.flightrecorder.rules.IRule"
            , "org.openjdk.jmc.flightrecorder.rules.jdk.cpu.HighJvmCpuRule"
            , "org.owasp.encoder.Encode"
            , "net.jpountz.lz4.LZ4Factory"
            , "org.jsoup.Jsoup"
            , "org.apache.commons.io.FileUtils");

    private static final String HEAP_DUMP_ON_OUT_OF_MEMORY_ERROR = "-XX:+HeapDumpOnOutOfMemoryError";

    @Test
    public void should_load_the_configurations_of_the_jvm_and_jfr_annotations_with_the_quickperf_artifacts_only() throws Exception {

        // GIVEN
        assertThat(loadableClassesAmong(CLASSES_OF_THE_THIRD_PARTY_LIBRARIES
                                      , JvmAnnotationConfigsWithoutThirdPartyLibrariesTest.class.getClassLoader()))
                .as("Classes of the third-party libraries on the class path of the test")
                .containsExactlyElementsOf(CLASSES_OF_THE_THIRD_PARTY_LIBRARIES);

        // quick-perf-core, quick-perf-jvm-core, quick-perf-jvm-annotations, quick-perf-jfr-annotations, and the classes of
        // this test. The parent is the platform class loader from Java 9 on, and the extension class loader on Java 8:
        // the JDK without the class path.
        URL[] quickPerfClassPath = locationsOf(QuickPerfConfigLoader.class, JVM.class, JvmConfigLoader.class
                                             , JfrConfigLoader.class, ConfigurationLoading.class);
        try (URLClassLoader quickPerfClassLoader = new URLClassLoader(quickPerfClassPath
                                                                    , ClassLoader.getSystemClassLoader().getParent())) {

            assertThat(loadableClassesAmong(CLASSES_OF_THE_THIRD_PARTY_LIBRARIES, quickPerfClassLoader))
                    .as("Classes of the third-party libraries loadable from " + Arrays.toString(quickPerfClassPath))
                    .isEmpty();

            // WHEN
            Map<String, List<String>> jvmOptionsByAnnotation = executeConfigurationLoadingWith(quickPerfClassLoader);

            // THEN
            Map<String, String> expectedJvmOptionByAnnotation = new LinkedHashMap<>();
            expectedJvmOptionByAnnotation.put("Xms", "-Xms20m");
            expectedJvmOptionByAnnotation.put("Xmx", "-Xmx20m");
            expectedJvmOptionByAnnotation.put("HeapSize", "-Xmx20m");
            expectedJvmOptionByAnnotation.put("JvmOptions", "-XX:+UseCompressedOops");
            expectedJvmOptionByAnnotation.put("UseGC", "-XX:+UseEpsilonGC");
            expectedJvmOptionByAnnotation.put("EnableGcLogging", HEAP_DUMP_ON_OUT_OF_MEMORY_ERROR);
            expectedJvmOptionByAnnotation.put("MeasureHeapAllocation", HEAP_DUMP_ON_OUT_OF_MEMORY_ERROR);
            expectedJvmOptionByAnnotation.put("ExpectMaxHeapAllocation", HEAP_DUMP_ON_OUT_OF_MEMORY_ERROR);
            expectedJvmOptionByAnnotation.put("ExpectNoHeapAllocation", HEAP_DUMP_ON_OUT_OF_MEMORY_ERROR);
            expectedJvmOptionByAnnotation.put("MeasureRSS", HEAP_DUMP_ON_OUT_OF_MEMORY_ERROR);
            expectedJvmOptionByAnnotation.put("ExpectMaxRSS", HEAP_DUMP_ON_OUT_OF_MEMORY_ERROR);
            expectedJvmOptionByAnnotation.put("ExpectNoJvmIssue", "-XX:+FlightRecorder");
            expectedJvmOptionByAnnotation.put("ProfileJvm", "-XX:+FlightRecorder");
            expectedJvmOptionByAnnotation.put("ProfileQuickPerfInTestJvm", "-XX:+FlightRecorder");

            assertThat(jvmOptionsByAnnotation.keySet()).as("Annotations needing a dedicated JVM")
                                                       .isEqualTo(new TreeSet<>(expectedJvmOptionByAnnotation.keySet()));
            for (Map.Entry<String, String> expectedJvmOption : expectedJvmOptionByAnnotation.entrySet()) {
                String annotation = expectedJvmOption.getKey();
                assertThat(jvmOptionsByAnnotation.get(annotation)).as("JVM options of @" + annotation)
                                                                  .contains(expectedJvmOption.getValue());
            }

        }

    }

    private static List<String> loadableClassesAmong(List<String> classNames, ClassLoader classLoader) {
        List<String> loadableClasses = new ArrayList<>();
        for (String className : classNames) {
            try {
                Class.forName(className, false, classLoader);
                loadableClasses.add(className);
            } catch (ClassNotFoundException notLoadable) {
                // Expected with the QuickPerf class loader
            }
        }
        return loadableClasses;
    }

    private static URL[] locationsOf(Class<?>... classes) {
        Set<URL> locations = new LinkedHashSet<>();
        for (Class<?> clazz : classes) {
            locations.add(clazz.getProtectionDomain().getCodeSource().getLocation());
        }
        return locations.toArray(new URL[0]);
    }

    // ServiceLoader finds the QuickPerfConfigLoader implementations with the context class loader, as the QuickPerf JUnit
    // extensions do
    @SuppressWarnings("unchecked")
    private static Map<String, List<String>> executeConfigurationLoadingWith(ClassLoader quickPerfClassLoader) throws Exception {
        Thread currentThread = Thread.currentThread();
        ClassLoader contextClassLoader = currentThread.getContextClassLoader();
        currentThread.setContextClassLoader(quickPerfClassLoader);
        try {
            Class<?> configurationLoadingClass = Class.forName(ConfigurationLoading.class.getName(), true, quickPerfClassLoader);
            assertThat(configurationLoadingClass.getClassLoader()).isSameAs(quickPerfClassLoader);
            Callable<Map<String, List<String>>> configurationLoading =
                    (Callable<Map<String, List<String>>>) configurationLoadingClass.getDeclaredConstructor().newInstance();
            return configurationLoading.call();
        } finally {
            currentThread.setContextClassLoader(contextClassLoader);
        }
    }

    /**
     * Executed with the QuickPerf class loader. As the QuickPerf JUnit extensions do, loads the configurations of the
     * QuickPerf annotations, keeps the annotations of each test method having a configuration, finds those needing a
     * dedicated JVM, and gets their JVM options. A test method per annotation.
     *
     * @return the JVM options of each annotation needing a dedicated JVM, by its simple name
     */
    public static class ConfigurationLoading implements Callable<Map<String, List<String>>> {

        @Xms(value = 20, unit = AllocationUnit.MEGA_BYTE)
        public void xms() { }

        @Xmx(value = 20, unit = AllocationUnit.MEGA_BYTE)
        public void xmx() { }

        @HeapSize(value = 20, unit = AllocationUnit.MEGA_BYTE)
        public void heap_size() { }

        @JvmOptions("-XX:+UseCompressedOops")
        public void jvm_options() { }

        @UseGC(GC.EPSILON_GC)
        public void use_gc() { }

        @EnableGcLogging
        public void enable_gc_logging() { }

        @MeasureHeapAllocation
        public void measure_heap_allocation() { }

        @ExpectMaxHeapAllocation(value = 1, unit = AllocationUnit.MEGA_BYTE)
        public void expect_max_heap_allocation() { }

        @ExpectNoHeapAllocation
        public void expect_no_heap_allocation() { }

        @MeasureRSS
        public void measure_rss() { }

        @ExpectMaxRSS(value = 100, unit = AllocationUnit.MEGA_BYTE)
        public void expect_max_rss() { }

        @ExpectNoJvmIssue
        public void expect_no_jvm_issue() { }

        @ProfileJvm
        public void profile_jvm() { }

        @ProfileQuickPerfInTestJvm
        public void profile_quick_perf_in_test_jvm() { }

        @Override
        public Map<String, List<String>> call() throws Exception {
            SetOfAnnotationConfigs annotationConfigs = QuickPerfConfigsLoader.INSTANCE.loadQuickPerfConfigs()
                                                                                      .getTestAnnotationConfigs();
            // No folder created
            WorkingFolder workingFolder = WorkingFolder.createOrRetrieveWorkingFolder(false);
            Map<String, List<String>> jvmOptionsByAnnotation = new TreeMap<>();
            for (Method testMethod : ConfigurationLoading.class.getDeclaredMethods()) {
                if (testMethod.getDeclaredAnnotations().length == 0) {
                    // call(), its bridge method, and methods added by instrumentation
                    continue;
                }
                for (Annotation perfAnnotation : AnnotationsExtractor.INSTANCE.extractAnnotationsFor(testMethod
                                                                                                   , annotationConfigs)) {
                    Annotation[] annotation = {perfAnnotation};
                    if (annotationConfigs.hasTestMethodToBeLaunchedInASpecificJvmWith(annotation)) {
                        List<String> jvmOptions = annotationConfigs.retrieveJvmOptionsFor(annotation, workingFolder)
                                                                   .asStrings(workingFolder);
                        jvmOptionsByAnnotation.put(perfAnnotation.annotationType().getSimpleName(), jvmOptions);
                    }
                }
            }
            return jvmOptionsByAnnotation;
        }

    }

}
