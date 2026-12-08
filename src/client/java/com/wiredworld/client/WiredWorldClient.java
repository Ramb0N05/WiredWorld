package com.wiredworld.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

/**
 * Client entry point of the wiredworld-client artifact. Registers only
 * presentation classes; contains no docker code (REQ-VAR-04, REQ-VAR-07).
 */
@Mod(value = "wiredworld", dist = Dist.CLIENT)
public final class WiredWorldClient {

    public WiredWorldClient() {
        DeviceScreens.register();
    }
}
