package com.wiredworld.client;

import com.wiredworld.network.ModNetworking;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client entry point of the wiredworld-client artifact. Registers only
 * presentation classes; contains no docker code (REQ-VAR-04, REQ-VAR-07).
 */
@Mod(value = "wiredworld", dist = Dist.CLIENT)
public final class WiredWorldClient {

    public WiredWorldClient() {
        DeviceScreens.register();
        ModNetworking.openGuiHandler = ClientGuiHandler::handleOpenGui;
        NeoForge.EVENT_BUS.addListener(ComputerFanLoopHandler::onClientTick);
    }
}
