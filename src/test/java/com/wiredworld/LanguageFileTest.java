package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-07: en_us and de_de are complete and key-identical. */
class LanguageFileTest {

    private static Set<String> keys(String json) {
        Set<String> keys = new TreeSet<>();
        for (String line : json.split("\n")) {
            String t = line.trim();
            if (t.startsWith("\"") && t.contains("\":")) {
                keys.add(t.substring(1, t.indexOf("\":")));
            }
        }
        return keys;
    }

    @Test
    void bothLanguagesComplete() throws Exception {
        Set<String> en = keys(Files.readString(Path.of("src/main/resources/assets/wiredworld/lang/en_us.json")));
        Set<String> de = keys(Files.readString(Path.of("src/main/resources/assets/wiredworld/lang/de_de.json")));
        assertTrue(!en.isEmpty(), "en_us must not be empty");
        assertEquals(en, de, "de_de must cover exactly the en_us keys");
    }
}
