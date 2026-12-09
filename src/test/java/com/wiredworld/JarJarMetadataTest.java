package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-02: jarjar metadata embeds jgrapht and docker-java, fastutil stays outside.
 *  Libraries that Minecraft itself ships as platform modules (commons-io,
 *  commons-compress, commons-lang3, guava, jna) must stay outside jarJar:
 *  embedding them makes the 1.21.1 production launch fail module resolution
 *  (ResolutionException: more than one module named org.apache.commons.compress). */
class JarJarMetadataTest {

    @Test
    void jarjarSelection() throws Exception {
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertTrue(buildGradle.contains("org.jgrapht:jgrapht-core"), "jgrapht must be jarjar-embedded");
        assertTrue(buildGradle.contains("com.github.docker-java:docker-java-core"), "docker-java must be jarjar-embedded");
        assertFalse(buildGradle.contains("jarJar(" + String.valueOf((char) 34) + "it.unimi.dsi"), "fastutil must not be jarjar-embedded");
    }

    @Test
    void minecraftShippedLibrariesNotEmbedded() throws Exception {
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        String quote = String.valueOf((char) 34);
        String[] shipped = {"commons-io:commons-io", "org.apache.commons:commons-compress",
                "org.apache.commons:commons-lang3", "com.google.guava:guava", "net.java.dev.jna:jna"};
        for (String lib : shipped) {
            assertFalse(buildGradle.contains("jarJar(" + quote + lib),
                    lib + " is shipped by Minecraft itself and must not be jarjar-embedded");
        }
    }
}
