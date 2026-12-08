package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-GRAPH-01: jgrapht-core is embedded via jar-in-jar metadata. */
class GraphLibraryEmbeddingTest {

    @Test
    void jgraphtInJarJar() throws Exception {
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertTrue(buildGradle.contains("jarJar(\"org.jgrapht:jgrapht-core:"), "jgrapht-core must be jarJar-embedded");
    }
}
