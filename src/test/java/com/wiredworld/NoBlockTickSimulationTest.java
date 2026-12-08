package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-ARCH-02: blocks must not override tick methods; simulation runs in the server tick. */
class NoBlockTickSimulationTest {

    @Test
    void noBlockTickOverrides() throws Exception {
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/wiredworld/blocks"))) {
            for (Path f : files.filter(p -> p.toString().endsWith("Block.java")).toList()) {
                String src = Files.readString(f);
                assertTrue(!src.contains("void tick(") && !src.contains("serverTick"),
                        "block must not simulate per-tick: " + f);
            }
        }
    }
}
