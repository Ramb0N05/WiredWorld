package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-05: mods.toml declares an update JSON path and update.json uses the
 *  {mod_version}+{mc_version} promo schema (1.0.0+1.21.1 / 1.0.0+26.3). */
class UpdateJsonTest {

    @Test
    void updateJsonPathDeclared() throws Exception {
        String toml = Files.readString(Path.of("src/main/templates/META-INF/neoforge.mods.toml"));
        assertTrue(toml.toLowerCase().contains("update"), "an update JSON reference must be declared");
    }

    @Test
    void updateJsonPromosUseArtifactVersionSchema() throws Exception {
        String json = Files.readString(Path.of("updates/update.json"));
        assertTrue(json.contains("\"1.21.1-latest\": \"1.0.0+1.21.1\""),
                "promo for 1.21.1 must be 1.0.0+1.21.1");
        assertTrue(json.contains("\"26.3-latest\": \"1.0.0+26.3\""),
                "promo for 26.3 must be 1.0.0+26.3");
    }
}
