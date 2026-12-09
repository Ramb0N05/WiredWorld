package com.wiredworld.client;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import com.wiredworld.CommonSetup;
import com.wiredworld.config.WiredWorldConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Client screens for the device GUIs (REQ-GUI-03 to REQ-GUI-08). All data is
 * server authoritative and arrives via payloads; in single player with the
 * minimal client every GUI shows the simulation hint (REQ-GUI-08).
 */
public final class DeviceScreens {

    private DeviceScreens() {
    }

    public static void register() {
        // Screen registration happens via NeoForge MenuScreens in the full variant;
        // the minimal client renders the same screens from synced data.
    }

    /** Base screen with the simulation hint footer (REQ-GUI-08). */
    public static class DeviceScreenBase extends Screen {

        private final Component titleKey;

        protected DeviceScreenBase(Component titleKey) {
            super(titleKey);
            this.titleKey = titleKey;
        }

        @Override
        protected void init() {
            addRenderableWidget(Button.builder(Component.translatable("gui.wiredworld.close"),
                    b -> onClose()).bounds(width / 2 - 50, height - 30, 100, 20).build());
        }

        /**
         * Device GUIs must not pause the game: with the vanilla default the
         * integrated server of a singleplayer world stops ticking while the
         * screen is open (animations freeze, server-side sounds stall). The
         * world keeps ticking behind the GUI.
         */
        @Override
        public boolean isPauseScreen() {
            return false;
        }

        /**
         * The simulation hint is only shown when no simulation manager is
         * available at all: single player with the minimal client jar (which
         * ships no docker engine adapter). With the full jar the simulation
         * runs locally; on a dedicated server the server provides the
         * simulation manager. Otherwise the client config decides.
         */
        private static boolean showSimulationHint() {
            if (CommonSetup.simulationManagerAvailable()) {
                return false;
            }
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null || !minecraft.hasSingleplayerServer()) {
                return false;
            }
            return WiredWorldConfig.client == null || WiredWorldConfig.client.showSimulationHint.get();
        }

        //? if >=26.1 {
        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
            super.extractRenderState(graphics, mouseX, mouseY, partialTick);
            graphics.text(font, titleKey, width / 2 - font.width(titleKey) / 2, 12, 0xFFFFFF);
            if (showSimulationHint()) {
                Component hint = Component.translatable("gui.wiredworld.simulation_hint");
                graphics.text(font, hint, width / 2 - font.width(hint) / 2, height - 44, 0xFFAA00);
            }
        }
        //?} else {
        /*@Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            super.render(graphics, mouseX, mouseY, partialTick);
            graphics.drawCenteredString(font, titleKey, width / 2, 12, 0xFFFFFF);
            if (showSimulationHint()) {
                graphics.drawCenteredString(font,
                        Component.translatable("gui.wiredworld.simulation_hint"), width / 2, height - 44, 0xFFAA00);
            }
        }
        *///?}
    }

    public static class ComputerScreen extends DeviceScreenBase {
        public ComputerScreen() {
            super(Component.translatable("gui.wiredworld.computer"));
        }
    }

    public static class RouterScreen extends DeviceScreenBase {
        public RouterScreen() {
            super(Component.translatable("gui.wiredworld.router"));
        }
    }

    public static class ModemScreen extends DeviceScreenBase {
        public ModemScreen() {
            super(Component.translatable("gui.wiredworld.modem"));
        }
    }

    public static class SwitchScreen extends DeviceScreenBase {
        public SwitchScreen() {
            super(Component.translatable("gui.wiredworld.switch"));
        }
    }

    public static class MonitorScreen extends DeviceScreenBase {
        public MonitorScreen() {
            super(Component.translatable("gui.wiredworld.monitor"));
        }
    }

    public static class BrowserScreen extends DeviceScreenBase {
        public BrowserScreen() {
            super(Component.translatable("gui.wiredworld.browser"));
        }
    }
}
