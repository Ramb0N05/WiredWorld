package com.wiredworld.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * SERVER config: <world>/serverconfig/wiredworld-server.toml.
 * Server-side GUI-relevant switches that are synced to clients.
 */
public final class WiredWorldServerConfig {

    public final ModConfigSpec spec;

    public final ModConfigSpec.BooleanValue syncGuiSettingsToClients;
    public final ModConfigSpec.BooleanValue allowDeviceGuiForNonOperators;

    public WiredWorldServerConfig(ModConfigSpec.Builder builder) {
        builder.push("sync");
        syncGuiSettingsToClients = builder
                .comment("Sync server-side GUI keys to connected clients without restart")
                .define("syncGuiSettingsToClients", true);
        builder.pop();
        builder.push("permissions");
        allowDeviceGuiForNonOperators = builder.define("allowDeviceGuiForNonOperators", true);
        builder.pop();
        spec = builder.build();
    }
}
