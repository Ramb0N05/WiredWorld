package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-BKP-06: compression none/gzip with level 1-9. */
class ExportCompressionTest {

    @Test
    void compressionConfigured() throws Exception {
        String cfg = Files.readString(Path.of("src/main/java/com/wiredworld/config/WiredWorldCommonConfig.java"));
        assertTrue(cfg.contains("exportCompression"), "exportCompression key must exist");
        assertTrue(cfg.contains("defineInRange(\"exportCompressionLevel\", 6, 1, 9)"),
                "compression level must be 1-9 with default 6");
    }
}
