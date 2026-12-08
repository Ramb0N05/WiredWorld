package com.wiredworld.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Registers the three config files of REQ-CFG-01: wiredworld-common.toml,
 * wiredworld-client.toml and <world>/serverconfig/wiredworld-server.toml.
 */
public final class WiredWorldConfig {

    public static WiredWorldCommonConfig common;
    public static WiredWorldClientConfig client;
    public static WiredWorldServerConfig server;

    private WiredWorldConfig() {
    }

    public static void register(ModContainer container) {
        common = new WiredWorldCommonConfig(new ModConfigSpec.Builder());
        //? if >=26.1 {
        container.registerConfig(ModConfig.Type.LOCAL, common.spec, "wiredworld-common.toml");
        //?} else {
        /*container.registerConfig(ModConfig.Type.COMMON, common.spec, "wiredworld-common.toml");
        *///?}
        client = new WiredWorldClientConfig(new ModConfigSpec.Builder());
        container.registerConfig(ModConfig.Type.CLIENT, client.spec, "wiredworld-client.toml");
        server = new WiredWorldServerConfig(new ModConfigSpec.Builder());
        //? if >=26.1 {
        container.registerConfig(ModConfig.Type.LOCAL, server.spec, "wiredworld-server.toml");
        //?} else {
        /*container.registerConfig(ModConfig.Type.SERVER, server.spec, "wiredworld-server.toml");
        *///?}
    }
}
