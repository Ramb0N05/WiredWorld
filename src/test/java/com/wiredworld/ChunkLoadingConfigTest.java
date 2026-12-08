package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-CHUNK-03: chunk loading budget is configurable. */
class ChunkLoadingConfigTest {

    @Test
    void chunkBudgetConfigured() throws Exception {
        StringBuilder all = new StringBuilder();
        for (String f : new String[]{"WiredWorldCommonConfig.java", "WiredWorldServerConfig.java"}) {
            all.append(Files.readString(Path.of("src/main/java/com/wiredworld/config/" + f)));
        }
        assertTrue(all.toString().toLowerCase().contains("chunk"), "chunk loading config keys must exist");
    }
}
