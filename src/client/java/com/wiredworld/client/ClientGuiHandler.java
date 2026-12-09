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
        minecraft.setScreenAndShow(screenFor(payload.screen(), payload.blockEntityPos()));
        //?} else {
        /*minecraft.setScreen(screenFor(payload.screen(), payload.blockEntityPos()));
        *///?}
    }

    private static Screen screenFor(String screen, long blockPos) {
        return switch (screen) {
            case "computer" -> new DeviceScreens.ComputerScreen(blockPos);
            case "router" -> new DeviceScreens.RouterScreen(blockPos);
            case "modem" -> new DeviceScreens.ModemScreen(blockPos);
            case "switch" -> new DeviceScreens.SwitchScreen(blockPos);
            case "monitor" -> new DeviceScreens.MonitorScreen(blockPos);
            case "browser" -> new DeviceScreens.BrowserScreen(blockPos);
            default -> null;
        };
    }
}
