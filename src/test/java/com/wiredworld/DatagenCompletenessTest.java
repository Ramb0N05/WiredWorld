package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-03: blockstates, models, lang and recipes exist for the registered blocks. */
class DatagenCompletenessTest {

    @Test
    void assetsPresent() throws Exception {
        String[] blocks = {"computer", "router", "switch", "modem", "network_cable", "browser_computer",
                "admin_browser_computer", "poe_injector", "poe_switch", "poe_extractor", "monitor", "monitor_cable"};
        for (String b : blocks) {
            assertTrue(Files.exists(Path.of("src/main/resources/assets/wiredworld/blockstates/" + b + ".json")), "missing blockstate for " + b);
            assertTrue(Files.exists(Path.of("src/main/resources/assets/wiredworld/models/block/" + b + ".json")), "missing block model for " + b);
        }
        assertTrue(Files.exists(Path.of("src/main/resources/assets/wiredworld/lang/en_us.json")));
        assertTrue(Files.exists(Path.of("src/main/resources/assets/wiredworld/lang/de_de.json")));
        try (Stream<Path> recipes = Files.walk(Path.of("src/main/resources/data/wiredworld/recipe"))) {
            assertTrue(recipes.filter(p -> p.toString().endsWith(".json")).count() > 0, "recipes must exist");
        }
    }
}
