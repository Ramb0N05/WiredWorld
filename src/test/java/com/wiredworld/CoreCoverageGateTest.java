package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-TST-01: JaCoCo coverage gate for the core packages is configured. */
class CoreCoverageGateTest {

    @Test
    void jacocoGateConfigured() throws Exception {
        String buildGradle = Files.readString(Path.of("build.gradle.kts"));
        assertTrue(buildGradle.contains("jacoco"), "jacoco plugin must be applied");
        assertTrue(buildGradle.contains("jacocoTestCoverageVerification"), "a coverage verification gate must exist");
    }
}
