package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ-LOG-01/02/03: mod log file under logs/wiredworld/, debug gate in the
 * common config, and errors routed into the mod log without latest.log
 * duplication (additivity=false).
 */
class ModLogSourceTest {

    @Test
    void modLogFileTarget() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/wiredworld/ModLog.java"));
        assertTrue(src.contains("logs"), "mod log must live under the game dir logs/");
        assertTrue(src.contains("wiredworld"), "mod log path must contain the mod id");
        assertTrue(src.contains("newBufferedWriter"), "mod log must be a dedicated file writer (no latest.log duplication)");
    }

    @Test
    void debugGateInConfig() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/wiredworld/config/WiredWorldCommonConfig.java"));
        assertTrue(src.contains("debugLogging"), "common config must define debugLogging");
        String log = Files.readString(Path.of("src/main/java/com/wiredworld/ModLog.java"));
        assertTrue(log.contains("debugLogging"), "ModLog must read the debugLogging config key");
    }

    @Test
    void errorsRoutedToModLog() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/wiredworld/ModErrorReporter.java"));
        assertTrue(src.contains("ModLog.error"), "mod errors must also land in the mod log file");
    }
}
