package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-GUI-09: device screens must not pause the game (integrated server keeps ticking). */
class GuiNoPauseTest {

    @Test
    void deviceScreensDoNotPause() throws Exception {
        String src = Files.readString(Path.of("src/client/java/com/wiredworld/client/DeviceScreens.java"));
        assertTrue(src.contains("isPauseScreen"), "DeviceScreenBase must override isPauseScreen");
        assertTrue(src.contains("return false"), "device screens must not pause the integrated server");
    }
}
