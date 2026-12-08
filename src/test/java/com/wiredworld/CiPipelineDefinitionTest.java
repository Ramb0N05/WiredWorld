package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-TST-02: ci.yml defines the branch matrix and runs without a docker daemon. */
class CiPipelineDefinitionTest {

    @Test
    void pipelineShape() throws Exception {
        String yml = Files.readString(Path.of(".github/workflows/ci.yml"));
        assertTrue(yml.contains("\"1.21.1\""), "matrix must include MC 1.21.1");
        assertTrue(yml.contains("\"26.3\""), "matrix must include MC 26.3");
        assertTrue(yml.contains("./gradlew build test runData"), "CI must run build, tests and datagen");
        assertTrue(yml.contains("runGameTestServer"), "CI must run the gametest suite with mock adapter");
    }
}
