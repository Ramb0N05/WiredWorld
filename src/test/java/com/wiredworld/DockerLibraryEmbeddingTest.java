package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-DOC-01: docker-java is embedded via jar-in-jar so the server artifact is self-contained. */
class DockerLibraryEmbeddingTest {

    @Test
    void dockerJavaInJarJar() throws Exception {
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertTrue(buildGradle.contains("jarJar(\"com.github.docker-java:docker-java-core:"), "docker-java-core must be embedded");
        assertTrue(buildGradle.contains("jarJar(\"com.github.docker-java:docker-java-api:"), "docker-java-api must be embedded");
        assertTrue(buildGradle.contains("jarJar(\"com.github.docker-java:docker-java-transport-okhttp:"), "okhttp transport must be embedded");
    }
}
