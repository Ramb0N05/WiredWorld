package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-VAR-07: the engine adapter is only reachable from server-side code, never from the client. */
class AdapterClientIsolationTest {

    @Test
    void adapterOnlyUsedServerSide() throws Exception {
        List<String> allowed = List.of("WiredWorld.java", "NetworkSimulationManager.java");
        try (var files = Files.walk(Path.of("src/main/java"))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                String src = Files.readString(f);
                if (src.contains("DockerEngineAdapter") && !src.contains("package com.wiredworld.docker")) {
                    String name = f.getFileName().toString();
                    assertTrue(allowed.contains(name),
                            "docker adapter referenced from non-server class: " + f);
                }
            }
        }
        try (var files = Files.walk(Path.of("src/client/java"))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                assertTrue(!Files.readString(f).contains("DockerEngineAdapter"),
                        "client must not see the adapter: " + f);
            }
        }
    }
}
