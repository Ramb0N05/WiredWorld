package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-05: mods.toml declares an update JSON path. */
class UpdateJsonTest {

    @Test
    void updateJsonPathDeclared() throws Exception {
        String toml = Files.readString(Path.of("src/main/templates/META-INF/neoforge.mods.toml"));
        assertTrue(toml.toLowerCase().contains("update"), "an update JSON reference must be declared");
    }
}
