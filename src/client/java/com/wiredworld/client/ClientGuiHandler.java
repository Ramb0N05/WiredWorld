package com.wiredworld.client;

import com.wiredworld.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Opens the device screens on the client when the server sends an OpenGuiPayload. */
public final class ClientGuiHandler {

    private ClientGuiHandler() {
    }

    public static void handleOpenGui(ModNetworking.OpenGuiPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        //? if >=26.1 {
        minecraft.setScreenAndShow(screenFor(payload.screen()));
        //?} else {
        /*minecraft.setScreen(screenFor(payload.screen()));
        *///?}
    }

    private static Screen screenFor(String screen) {
        return switch (screen) {
            case "computer" -> new DeviceScreens.ComputerScreen();
            case "router" -> new DeviceScreens.RouterScreen();
            case "modem" -> new DeviceScreens.ModemScreen();
            case "switch" -> new DeviceScreens.SwitchScreen();
            case "monitor" -> new DeviceScreens.MonitorScreen();
            case "browser" -> new DeviceScreens.BrowserScreen();
            default -> null;
        };
    }
}
