package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-GRAPH-02: fastutil types are used, but no fastutil artifact is embedded in the jar. */
class FastutilMappingTest {

    @Test
    void fastutilUsedButNotEmbedded() throws Exception {
        String graph = Files.readString(Path.of("src/main/java/com/wiredworld/core/CableGraph.java"));
        assertTrue(graph.contains("it.unimi.dsi.fastutil"), "core graph must use fastutil types");
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertFalse(buildGradle.contains("jarJar(\"it.unimi.dsi:fastutil"), "fastutil must not be jarJar-embedded");
    }
}
