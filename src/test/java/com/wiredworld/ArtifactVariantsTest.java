package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-VAR-01: both artifacts (server/full and client) are produced from one mod id. */
class ArtifactVariantsTest {

    private static final String Q = String.valueOf((char) 34);

    @Test
    void twoArtifactsConfigured() throws Exception {
        String gradleProps = Files.readString(Path.of("gradle.properties"));
        assertTrue(gradleProps.contains("mod_id=wiredworld"), "mod id must be wiredworld");
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertTrue(buildGradle.contains("archivesName = mod_id"), "archives name must derive from mod_id");
        assertTrue(Files.exists(Path.of("src/main/templates/META-INF/neoforge.mods.toml")),
                "neoforge.mods.toml must exist in main templates");
        String modsToml = Files.readString(Path.of("src/main/templates/META-INF/neoforge.mods.toml"));
        assertTrue(modsToml.contains("modId = " + Q + "${mod_id}" + Q), "mods.toml must reference the mod id");
        assertTrue(Files.exists(Path.of("src/client/java")), "client source set must exist for the client artifact");
    }
}
