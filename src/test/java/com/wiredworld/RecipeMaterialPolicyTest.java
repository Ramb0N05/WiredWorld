package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** REQ-STD-11: no diamond/netherite/ender pearls in recipes; gold only in the circuit board. */
class RecipeMaterialPolicyTest {

    @Test
    void forbiddenMaterialsAbsent() throws Exception {
        try (Stream<Path> files = Files.walk(Path.of("src/main/resources/data"))) {
            for (Path f : files.filter(p -> p.toString().endsWith(".json")).toList()) {
                String json = Files.readString(f);
                assertFalse(json.contains("minecraft:diamond"), "no diamonds in recipes: " + f);
                assertFalse(json.contains("minecraft:netherite"), "no netherite in recipes: " + f);
                assertFalse(json.contains("minecraft:ender_pearl"), "no ender pearls in recipes: " + f);
            }
        }
    }
}
