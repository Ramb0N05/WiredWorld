package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * REQ-SND-01/02/05: the three sound events exist in sounds.json, the OGG files
 * are present, and ModSounds registers the power-on beep.
 */
class SoundAssetsTest {

    private static final Path SOUNDS = Path.of("src/main/resources/assets/wiredworld/sounds");

    @Test
    void soundEventsAndFilesPresent() throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/wiredworld/sounds.json"));
        for (String event : new String[]{"computer_fan", "modem_handshake", "power_on_beep"}) {
            assertTrue(json.contains("\"" + event + "\""), "sounds.json must declare " + event);
            assertTrue(Files.exists(SOUNDS.resolve(event + ".ogg")), event + ".ogg must exist");
        }
    }

    @Test
    void modSoundsRegistersAllEvents() throws Exception {
        String src = Files.readString(Path.of("src/main/java/com/wiredworld/ModSounds.java"));
        for (String event : new String[]{"computer_fan", "modem_handshake", "power_on_beep"}) {
            assertTrue(src.contains("\"" + event + "\""), "ModSounds must register " + event);
        }
    }

    @Test
    void fanLoopAndBeepWired() throws Exception {
        String loop = Files.readString(Path.of("src/client/java/com/wiredworld/client/ComputerFanSound.java"));
        assertTrue(loop.contains("looping = true"), "fan sound must loop seamlessly");
        String handler = Files.readString(Path.of("src/client/java/com/wiredworld/client/ComputerFanLoopHandler.java"));
        assertTrue(handler.contains("DeviceRole.COMPUTER"), "fan loop must apply to computers only");
        assertTrue(handler.contains("DeviceBlock.POWERED"), "fan loop must follow the powered state");
        String manager = Files.readString(Path.of("src/main/java/com/wiredworld/network/NetworkSimulationManager.java"));
        assertTrue(manager.contains("POWER_ON_BEEP"), "power-on beep must play on entering powered");
    }
}
