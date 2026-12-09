package com.wiredworld.client;

import com.wiredworld.CommonSetup;
import com.wiredworld.network.ModNetworking;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client entry point of the wiredworld-client artifact. Registers the shared
 * content (blocks, items, payloads, config) plus the presentation classes;
 * contains no docker code (REQ-VAR-04, REQ-VAR-07).
 */
@Mod(value = "wiredworld", dist = Dist.CLIENT)
public final class WiredWorldClient {

    public WiredWorldClient(IEventBus modBus, ModContainer container) {
        CommonSetup.register(modBus, container);
        DeviceScreens.register();
        ModNetworking.openGuiHandler = ClientGuiHandler::handleOpenGui;
        NeoForge.EVENT_BUS.addListener(ComputerFanLoopHandler::onClientTick);
    }
}
