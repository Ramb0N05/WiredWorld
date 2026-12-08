package com.wiredworld.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** CLIENT config: config/wiredworld-client.toml with GUI preferences (REQ-CFG-01). */
public final class WiredWorldClientConfig {

    public final ModConfigSpec spec;

    public final ModConfigSpec.BooleanValue terminalAntialiasing;
    public final ModConfigSpec.IntValue terminalFontScalePercent;
    public final ModConfigSpec.BooleanValue showSimulationHint;

    public WiredWorldClientConfig(ModConfigSpec.Builder builder) {
        builder.push("terminal");
        terminalAntialiasing = builder.define("antialiasing", true);
        terminalFontScalePercent = builder.defineInRange("fontScalePercent", 100, 50, 300);
        builder.pop();
        builder.push("gui");
        showSimulationHint = builder
                .comment("Show the hint that the simulation only runs with the full variant (REQ-GUI-08)")
                .define("showSimulationHint", true);
        builder.pop();
        spec = builder.build();
    }
}
