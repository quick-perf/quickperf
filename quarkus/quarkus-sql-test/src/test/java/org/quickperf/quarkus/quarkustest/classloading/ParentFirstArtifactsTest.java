/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.classloading;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Checks the parent-first artifacts of quick-perf-sql-quarkus (parentFirstArtifacts in quarkus/sql-quarkus/runtime/pom.xml)
 * against the dependencies of the QuickPerf artifacts shared by the QuickPerf JUnit extension and the application:
 * quick-perf-sql-quarkus, the QuickPerf JUnit extension of the class path (quick-perf-junit5 or quick-perf-junit6
 * depending on the Maven profile), and every QuickPerf annotation library of the class path, a jar providing
 * META-INF/services/org.quickperf.config.library.QuickPerfConfigLoader. QuickPerf recognizes an annotation by its
 * class: with an annotation library missing from the list, QuickPerf ignores its annotations on a @QuarkusTest class
 * that Quarkus loads with its own class loader (from Quarkus 3.22 on, and under continuous testing). Another missing
 * dependency only fails under continuous testing (mvn quarkus:test). A third-party library loaded parent-first must be
 * loaded parent-first with all its dependencies.
 * <p>
 * The dependencies are read from the POMs that Maven packages in the jars,
 * META-INF/maven/&lt;groupId&gt;/&lt;artifactId&gt;/pom.xml, and the coordinates of a jar from its pom.properties. The
 * test is skipped when a QuickPerf artifact is a directory of classes, as in a reactor build stopped before the package
 * phase or in an IDE: run mvn verify or install. A third-party artifact without this POM is considered to have no
 * dependency.
 */
public class ParentFirstArtifactsTest {

    private static final String EXTENSION = "org.quickperf:quick-perf-sql-quarkus";

    private static final String EXTENSION_DEPLOYMENT_ARTIFACT = "org.quickperf:quick-perf-sql-quarkus-deployment:";

    private static final String EXTENSION_DESCRIPTOR = "META-INF/quarkus-extension.properties";

    // The QuickPerf JUnit extensions, by their class
    private static final List<String> QUICK_PERF_JUNIT_EXTENSIONS = Arrays.asList(
              "org/quickperf/junit5/QuickPerfTestExtension.class"
            , "org/quickperf/junit6/QuickPerfTestExtension.class");

    private static final String ANNOTATION_LIBRARY_SERVICE = "META-INF/services/org.quickperf.config.library.QuickPerfConfigLoader";

    // The annotation libraries of the QuickPerf BOM: the pom.xml of this module puts them on the class path, so that this
    // test checks them
    private static final List<String> ANNOTATION_LIBRARIES = Arrays.asList("org.quickperf:quick-perf-sql-annotations"
                                                                         , "org.quickperf:quick-perf-jvm-annotations"
                                                                         , "org.quickperf:quick-perf-jfr-annotations");

    // Not loaded parent-first, with the reason: only the analysis of the JFR recording of a test executed in a
    // dedicated JVM and the RSS measure use them, and the annotations needing a dedicated JVM do not work on a
    // @QuarkusTest test. Loading the configurations of the annotations, which QuickPerf does for every test, does not
    // load their classes.
    // JvmAnnotationConfigsWithoutThirdPartyLibrariesTest of quick-perf-jfr-annotations checks it for quick-perf-core,
    // quick-perf-jvm-annotations and quick-perf-jfr-annotations, the QuickPerf artifacts declaring or using them
    // (quick-perf-sql-annotations does not use them), and continuous-testing.sh checks it for every parent-first
    // artifact. Loading them parent-first would change how every application using quick-perf-sql-quarkus loads them:
    // Quarkus applies the parent-first artifacts to the artifacts of the application too. So only QuickPerf artifacts
    // and other artifacts of NOT_SHARED can depend on them: a third-party library loaded parent-first is loaded with
    // all its dependencies, see should_not_split_a_third_party_library_between_two_class_loaders.
    private static final String ONLY_THE_JFR_ANALYSIS_USES_IT = "only the analysis of the JFR recording of a test"
                                                              + " executed in a dedicated JVM uses it";

    private static final Map<String, String> NOT_SHARED = Map.of(
              "commons-io:commons-io", "quick-perf-core, which does not use it: only the RSS measure (ProcessStatus"
                                     + " of quick-perf-jvm-annotations) uses it"
            , "org.jsoup:jsoup", "quick-perf-jfr-annotations: " + ONLY_THE_JFR_ANALYSIS_USES_IT
            , "org.openjdk.jmc:flightrecorder.rules.jdk", "quick-perf-jfr-annotations, JDK Mission Control (JMC): "
                                                        + ONLY_THE_JFR_ANALYSIS_USES_IT
            , "org.openjdk.jmc:flightrecorder.rules", "JMC: " + ONLY_THE_JFR_ANALYSIS_USES_IT
            , "org.openjdk.jmc:flightrecorder", "JMC: " + ONLY_THE_JFR_ANALYSIS_USES_IT
            , "org.openjdk.jmc:common", "JMC: " + ONLY_THE_JFR_ANALYSIS_USES_IT
            , "org.owasp.encoder:encoder", "org.openjdk.jmc:common and flightrecorder.rules (JMC): "
                                         + ONLY_THE_JFR_ANALYSIS_USES_IT
            , "org.lz4:lz4-java", "org.openjdk.jmc:common and flightrecorder.rules (JMC): "
                                + ONLY_THE_JFR_ANALYSIS_USES_IT);

    private static final String QUICK_PERF_GROUP_ID = "org.quickperf";

    // Quarkus decides how it loads its artifacts and those of JUnit
    private static final List<String> GROUP_IDS_LOADED_BY_QUARKUS = Arrays.asList("io.quarkus", "org.junit.jupiter"
            , "org.junit.platform", "org.opentest4j", "org.apiguardian");

    private static final Pattern POM_PROPERTIES = Pattern.compile("META-INF/maven/[^/]+/[^/]+/pom\\.properties");

    @Test
    public void should_load_parent_first_the_artifacts_shared_by_the_quickperf_junit_extension_and_the_application() throws Exception {

        // GIVEN
        URL descriptorUrl = descriptorOfTheExtension();
        assertThat(artifactOf(descriptorUrl)).as("Artifact of " + descriptorUrl).isEqualTo(EXTENSION);
        Set<String> parentFirstArtifacts = parentFirstArtifactsIn(descriptorUrl);

        // WHEN
        Set<String> rootArtifacts = rootArtifacts();
        Set<String> dependencyClosure = dependenciesInTheClosureOf(rootArtifacts).keySet();
        Set<String> sharedArtifacts = new TreeSet<>(dependencyClosure);
        sharedArtifacts.remove(EXTENSION);
        sharedArtifacts.removeAll(NOT_SHARED.keySet());

        // THEN
        Set<String> missingArtifacts = new TreeSet<>(sharedArtifacts);
        missingArtifacts.removeAll(parentFirstArtifacts);
        assertThat(missingArtifacts).as("Artifacts to add to parentFirstArtifacts in quarkus/sql-quarkus/runtime/pom.xml,"
                                      + " or to NOT_SHARED with the reason. Shared artifacts: " + sharedArtifacts
                                      + ". Root artifacts: " + rootArtifacts).isEmpty();

        Set<String> artifactsNotToLoadParentFirst = new TreeSet<>();
        for (String parentFirstArtifact : parentFirstArtifacts) {
            if (isOnTheClassPath(parentFirstArtifact) && !sharedArtifacts.contains(parentFirstArtifact)) {
                artifactsNotToLoadParentFirst.add(parentFirstArtifact);
            }
        }
        assertThat(artifactsNotToLoadParentFirst).as("Artifacts of the class path to remove from parentFirstArtifacts"
                                                   + " in quarkus/sql-quarkus/runtime/pom.xml, or from NOT_SHARED."
                                                   + " Shared artifacts: " + sharedArtifacts).isEmpty();

        Set<String> notSharedArtifactsNotInTheClosure = new TreeSet<>(NOT_SHARED.keySet());
        notSharedArtifactsNotInTheClosure.removeAll(dependencyClosure);
        assertThat(notSharedArtifactsNotInTheClosure).as("Artifacts to remove from NOT_SHARED: no root artifact depends"
                                                       + " on them anymore. Root artifacts: " + rootArtifacts).isEmpty();

    }

    // Quarkus loads parent-first every artifact of the class path having the coordinates of a parent-first artifact,
    // including the artifacts of the application, even when no QuickPerf artifact depends on them. A third-party library
    // loaded parent-first without one of its dependencies would be split between two class loaders: the application
    // passing it an object of this dependency would fail with a LinkageError (loader constraint violation), and under
    // continuous testing the library would not find this dependency.
    @Test
    public void should_not_split_a_third_party_library_between_two_class_loaders() throws Exception {

        // GIVEN
        Map<String, Set<String>> dependenciesInTheClosure = dependenciesInTheClosureOf(rootArtifacts());

        // WHEN
        Set<String> splitDependencies = new TreeSet<>();
        for (Map.Entry<String, Set<String>> artifactDependencies : dependenciesInTheClosure.entrySet()) {
            String artifact = artifactDependencies.getKey();
            if (artifact.startsWith(QUICK_PERF_GROUP_ID + ":") || NOT_SHARED.containsKey(artifact)) {
                // The API of QuickPerf does not expose the classes of the artifacts of NOT_SHARED, and an artifact of
                // NOT_SHARED is not loaded parent-first
                continue;
            }
            for (String dependency : artifactDependencies.getValue()) {
                if (NOT_SHARED.containsKey(dependency)) {
                    splitDependencies.add(artifact + " -> " + dependency);
                }
            }
        }

        // THEN
        assertThat(splitDependencies).as("Third-party artifacts loaded parent-first, depending on an artifact of"
                                       + " NOT_SHARED: remove this artifact from NOT_SHARED and add it to"
                                       + " parentFirstArtifacts in quarkus/sql-quarkus/runtime/pom.xml").isEmpty();

    }

    // The descriptor of quick-perf-sql-quarkus, found by its content: its URL is a directory of classes in a reactor build
    private static URL descriptorOfTheExtension() throws IOException {
        List<URL> descriptorUrls = new ArrayList<>();
        for (URL url : Collections.list(classLoader().getResources(EXTENSION_DESCRIPTOR))) {
            String deploymentArtifact = load(url).getProperty("deployment-artifact", "");
            if (deploymentArtifact.startsWith(EXTENSION_DEPLOYMENT_ARTIFACT)) {
                descriptorUrls.add(url);
            }
        }
        assertThat(descriptorUrls).as(EXTENSION_DESCRIPTOR + " of quick-perf-sql-quarkus on the class path, whose"
                                    + " deployment-artifact is " + EXTENSION_DEPLOYMENT_ARTIFACT + "<version>").hasSize(1);
        return descriptorUrls.get(0);
    }

    private static Set<String> parentFirstArtifactsIn(URL descriptorUrl) throws IOException {
        String parentFirstArtifacts = load(descriptorUrl).getProperty("parent-first-artifacts");
        assertThat(parentFirstArtifacts).as("parent-first-artifacts of " + descriptorUrl).isNotNull();
        return new TreeSet<>(Arrays.asList(parentFirstArtifacts.split(",")));
    }

    // quick-perf-sql-quarkus, the QuickPerf JUnit extension and the QuickPerf annotation libraries
    private static Set<String> rootArtifacts() throws IOException {

        Set<String> rootArtifacts = new LinkedHashSet<>();
        rootArtifacts.add(EXTENSION);

        List<String> junitExtensions = new ArrayList<>();
        for (String junitExtensionClass : QUICK_PERF_JUNIT_EXTENSIONS) {
            URL url = classLoader().getResource(junitExtensionClass);
            if (url != null) {
                junitExtensions.add(artifactOf(url));
            }
        }
        assertThat(junitExtensions).as("The QuickPerf JUnit extensions of the class path: exactly one is expected")
                                   .hasSize(1);
        rootArtifacts.addAll(junitExtensions);

        Set<String> annotationLibraries = new TreeSet<>();
        for (URL url : Collections.list(classLoader().getResources(ANNOTATION_LIBRARY_SERVICE))) {
            annotationLibraries.add(artifactOf(url));
        }
        assertThat(annotationLibraries).as("The QuickPerf annotation libraries of the class path, providing "
                                         + ANNOTATION_LIBRARY_SERVICE).containsAll(ANNOTATION_LIBRARIES);
        rootArtifacts.addAll(annotationLibraries);

        return rootArtifacts;

    }

    // The coordinates groupId:artifactId of the jar holding the resource, from its pom.properties
    private static String artifactOf(URL resourceUrl) throws IOException {
        assumeTrue("jar".equals(resourceUrl.getProtocol())
                 , resourceUrl + " is not in a jar: this test reads the POMs that Maven packages in the jars of the"
                 + " QuickPerf artifacts. Run mvn verify or mvn install, not a build stopped before the package phase"
                 + " or an IDE using the directories of classes of the QuickPerf modules.");
        JarURLConnection connection = (JarURLConnection) resourceUrl.openConnection();
        File jar;
        try {
            jar = new File(connection.getJarFileURL().toURI());
        } catch (Exception e) {
            throw new IllegalStateException("Jar of " + resourceUrl, e);
        }
        List<Properties> pomProperties = new ArrayList<>();
        try (JarFile jarFile = new JarFile(jar)) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (POM_PROPERTIES.matcher(entry.getName()).matches()) {
                    Properties properties = new Properties();
                    try (InputStream entryStream = jarFile.getInputStream(entry)) {
                        properties.load(entryStream);
                    }
                    pomProperties.add(properties);
                }
            }
        }
        assertThat(pomProperties).as("META-INF/maven/*/*/pom.properties of " + jar).hasSize(1);
        Properties properties = pomProperties.get(0);
        return properties.getProperty("groupId") + ":" + properties.getProperty("artifactId");
    }

    // The root artifacts and their compile and runtime dependencies, transitively, without the optional ones and the
    // artifacts loaded by Quarkus: the dependencies of each of these artifacts
    private static Map<String, Set<String>> dependenciesInTheClosureOf(Set<String> rootArtifacts) throws Exception {
        Map<String, Set<String>> dependenciesInTheClosure = new TreeMap<>();
        Deque<String> artifactsToVisit = new ArrayDeque<>(rootArtifacts);
        while (!artifactsToVisit.isEmpty()) {
            String artifact = artifactsToVisit.pop();
            if (isLoadedByQuarkus(artifact) || dependenciesInTheClosure.containsKey(artifact)) {
                continue;
            }
            Set<String> dependencies = dependenciesOf(artifact);
            dependenciesInTheClosure.put(artifact, dependencies);
            artifactsToVisit.addAll(dependencies);
        }
        return dependenciesInTheClosure;
    }

    private static Set<String> dependenciesOf(String artifact) throws Exception {
        Set<String> dependencies = new LinkedHashSet<>();
        URL pom = pomOf(artifact);
        if (pom == null) {
            return dependencies;
        }
        Document document;
        try (InputStream pomStream = pom.openStream()) {
            document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(pomStream);
        }
        // The dependencies of the project, not of its dependencyManagement or of its profiles
        Element dependenciesElement = childElement(document.getDocumentElement(), "dependencies");
        if (dependenciesElement == null) {
            return dependencies;
        }
        NodeList dependencyNodes = dependenciesElement.getElementsByTagName("dependency");
        for (int i = 0; i < dependencyNodes.getLength(); i++) {
            Element dependency = (Element) dependencyNodes.item(i);
            String scope = childText(dependency, "scope", "compile");
            boolean optional = Boolean.parseBoolean(childText(dependency, "optional", "false"));
            if (!optional && (scope.equals("compile") || scope.equals("runtime"))) {
                dependencies.add(childText(dependency, "groupId", null) + ":" + childText(dependency, "artifactId", null));
            }
        }
        return dependencies;
    }

    private static Element childElement(Element parent, String name) {
        for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child instanceof Element && name.equals(child.getNodeName())) {
                return (Element) child;
            }
        }
        return null;
    }

    private static String childText(Element parent, String name, String defaultValue) {
        Element child = childElement(parent, name);
        return child == null ? defaultValue : child.getTextContent().trim();
    }

    private static boolean isLoadedByQuarkus(String artifact) {
        String groupId = artifact.substring(0, artifact.indexOf(':'));
        return GROUP_IDS_LOADED_BY_QUARKUS.contains(groupId);
    }

    private static boolean isOnTheClassPath(String artifact) {
        return pomOf(artifact) != null;
    }

    private static URL pomOf(String artifact) {
        String[] coordinates = artifact.split(":");
        return classLoader().getResource("META-INF/maven/" + coordinates[0] + "/" + coordinates[1] + "/pom.xml");
    }

    private static Properties load(URL url) throws IOException {
        Properties properties = new Properties();
        try (InputStream stream = url.openStream()) {
            properties.load(stream);
        }
        return properties;
    }

    private static ClassLoader classLoader() {
        return ParentFirstArtifactsTest.class.getClassLoader();
    }

}
