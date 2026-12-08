package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-BLK-02: exact block state properties per block type. */
class BlockStatePropertiesTest {

    @Test
    void exactPropertiesPerBlock() throws Exception {
        Map<String, String[]> expected = Map.of(
                "CableBlock.java", new String[]{"NORTH", "SOUTH", "EAST", "WEST", "UP", "DOWN"},
                "DeviceBlock.java", new String[]{"ONLINE", "ERROR", "POWERED"},
                "SwitchBlock.java", new String[]{"AXIS", "PRIMARY", "POWERED", "LENGTH"},
                "MonitorBlock.java", new String[]{"FACING", "WIDTH", "HEIGHT", "COLUMN", "ROW"},
                "MonitorCableBlock.java", new String[]{"NORTH", "SOUTH", "EAST", "WEST", "UP", "DOWN"},
                "PoeInjectorBlock.java", new String[]{"POWERED"},
                "PoeExtractorBlock.java", new String[]{"POWERED"});
        for (var entry : expected.entrySet()) {
            String src = Files.readString(Path.of("src/main/java/com/wiredworld/blocks/" + entry.getKey()));
            for (String prop : entry.getValue()) {
                assertTrue(src.contains(prop), entry.getKey() + " must declare property " + prop);
            }
        }
    }
}
