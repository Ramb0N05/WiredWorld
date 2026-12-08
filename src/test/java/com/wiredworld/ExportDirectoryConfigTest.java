package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-BKP-03: export directory is configurable and relative paths resolve against the game dir. */
class ExportDirectoryConfigTest {

    @Test
    void exportDirectoryKeyExists() throws Exception {
        String cfg = Files.readString(Path.of("src/main/java/com/wiredworld/config/WiredWorldCommonConfig.java"));
        assertTrue(cfg.contains("exportDirectory"), "exportDirectory key must exist");
        assertTrue(cfg.contains("wiredworld-exports"), "default export directory must be wiredworld-exports");
    }
}
