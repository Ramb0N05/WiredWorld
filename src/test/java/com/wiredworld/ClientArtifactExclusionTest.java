package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-VAR-04: the client artifact must not contain docker-java classes. */
class ClientArtifactExclusionTest {

    @Test
    void clientSourcesDoNotTouchDockerAdapter() throws Exception {
        try (Stream<Path> files = Files.walk(Path.of("src/client/java"))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String src = Files.readString(f);
                assertTrue(!src.contains("com.wiredworld.docker"),
                        "client source must not reference the docker adapter: " + f);
            }
        }
    }
}
