package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-BLK-01: persistent configuration lives only in block entities, not in block classes. */
class BlockEntityStorageTest {

    @Test
    void configOnlyInBlockEntities() throws Exception {
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/wiredworld/blocks"))) {
            for (Path f : files.filter(p -> p.toString().endsWith("Block.java")).toList()) {
                String src = Files.readString(f);
                assertFalse(src.contains("SavedData") || src.contains("PersistentData"),
                        "block class must not hold persistent config: " + f);
            }
        }
        assertTrue(Files.exists(Path.of("src/main/java/com/wiredworld/blocks/DeviceBlockEntity.java")));
        assertTrue(Files.exists(Path.of("src/main/java/com/wiredworld/blocks/SwitchBlockEntity.java")));
        assertTrue(Files.exists(Path.of("src/main/java/com/wiredworld/blocks/MonitorBlockEntity.java")));
    }
}
