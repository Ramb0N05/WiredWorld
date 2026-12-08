package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-01: neoforge.mods.toml declares the version schema for both artifacts. */
class ModsTomlVersionTest {

    private static final String Q = String.valueOf((char) 34);

    @Test
    void versionSchemaDeclared() throws Exception {
        String toml = Files.readString(Path.of("src/main/templates/META-INF/neoforge.mods.toml"));
        assertTrue(toml.contains("modId = " + Q + "${mod_id}" + Q), "mods.toml must reference the mod id");
        assertTrue(toml.contains("version = " + Q + "${mod_version}" + Q), "version must be declared");
        String gradleProps = Files.readString(Path.of("gradle.properties"));
        assertTrue(gradleProps.contains("mod_id=wiredworld"), "mod id must be wiredworld");
        assertTrue(gradleProps.contains("mod_version="), "mod version must be declared");
    }
}
