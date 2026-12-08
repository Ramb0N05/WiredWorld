package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-02: jarjar metadata embeds jgrapht and docker-java, fastutil stays outside. */
class JarJarMetadataTest {

    @Test
    void jarjarSelection() throws Exception {
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertTrue(buildGradle.contains("org.jgrapht:jgrapht-core"), "jgrapht must be jarjar-embedded");
        assertTrue(buildGradle.contains("com.github.docker-java:docker-java-core"), "docker-java must be jarjar-embedded");
        assertFalse(buildGradle.contains("jarJar(" + String.valueOf((char) 34) + "it.unimi.dsi"), "fastutil must not be jarjar-embedded");
    }
}
