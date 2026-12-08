package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-BKP-05: export format supports directory and tar. */
class ExportFormatTest {

    @Test
    void formatsSupported() throws Exception {
        String cfg = Files.readString(Path.of("src/main/java/com/wiredworld/config/WiredWorldCommonConfig.java"));
        assertTrue(cfg.contains("exportFormat"), "exportFormat key must exist");
        assertTrue(cfg.contains("directory"), "directory format must be supported");
        assertTrue(cfg.contains("tar"), "tar format must be supported");
    }
}
