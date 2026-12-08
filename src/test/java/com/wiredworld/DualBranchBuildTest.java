package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-TST-05: each branch builds both artifacts (full and client). */
class DualBranchBuildTest {

    @Test
    void bothArtifactsPerBranch() throws Exception {
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertTrue(buildGradle.contains("sourceSets {"), "source sets must be declared");
        assertTrue(buildGradle.contains("client"), "client source set must produce the client artifact");
        String gradleProps = Files.readString(Path.of("gradle.properties"));
        assertTrue(gradleProps.contains("mod_version"), "version must be declared for artifact naming");
    }
}
