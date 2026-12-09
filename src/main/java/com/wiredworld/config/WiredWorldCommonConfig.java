package com.wiredworld.config;

import com.wiredworld.core.AddressModel;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * COMMON config: config/wiredworld-common.toml with all keys of REQ-CFG-02
 * (groups docker, network, chunkloading, images, resources, lifecycle,
 * security, volumes, browser, monitor, poe).
 */
public final class WiredWorldCommonConfig {

    public final ModConfigSpec spec;

    public final ModConfigSpec.ConfigValue<String> dockerEndpoint;
    public final ModConfigSpec.IntValue dockerConnectTimeoutMs;
    public final ModConfigSpec.IntValue dockerRequestTimeoutMs;
    public final ModConfigSpec.ConfigValue<String> uplinkNetworkName;
    public final ModConfigSpec.ConfigValue<String> supernet;
    public final ModConfigSpec.BooleanValue chunkLoadingEnabled;
    public final ModConfigSpec.IntValue maxChunksPerNetwork;
    public final ModConfigSpec.ConfigValue<String> computerDefaultImage;
    public final ModConfigSpec.BooleanValue computerAllowOverride;
    public final ModConfigSpec.BooleanValue allowExternalRegistries;
    public final ModConfigSpec.LongValue defaultCpuLimit;
    public final ModConfigSpec.LongValue defaultMemoryMb;
    public final ModConfigSpec.LongValue defaultPidsLimit;
    public final ModConfigSpec.BooleanValue stopContainersOnServerStop;
    public final ModConfigSpec.BooleanValue allowPrivilegedProfiles;
    public final ModConfigSpec.ConfigValue<String> exportDirectory;
    public final ModConfigSpec.ConfigValue<String> importDirectory;
    public final ModConfigSpec.IntValue exportIntervalHours;
    public final ModConfigSpec.ConfigValue<String> exportFormat;
    public final ModConfigSpec.ConfigValue<String> exportCompression;
    public final ModConfigSpec.IntValue exportCompressionLevel;
    public final ModConfigSpec.ConfigValue<String> browserImage;
    public final ModConfigSpec.ConfigValue<String> browserDefaultHomeUrl;
    public final ModConfigSpec.ConfigValue<List<? extends String>> browserResolutions;
    public final ModConfigSpec.ConfigValue<String> browserDefaultResolution;
    public final ModConfigSpec.IntValue browserMaxFps;
    public final ModConfigSpec.IntValue browserColorDepthBits;
    public final ModConfigSpec.LongValue browserCpuLimit;
    public final ModConfigSpec.LongValue browserMemoryMb;
    public final ModConfigSpec.LongValue browserPidsLimit;
    public final ModConfigSpec.LongValue browserShmMb;
    public final ModConfigSpec.BooleanValue enableAdminBrowser;
    public final ModConfigSpec.ConfigValue<String> monitorImagesDirectory;
    public final ModConfigSpec.IntValue monitorMaxFps;
    public final ModConfigSpec.IntValue monitorColorDepthBits;
    public final ModConfigSpec.BooleanValue enablePoe;
    public final ModConfigSpec.IntValue poeMaxHops;
    public final ModConfigSpec.BooleanValue debugLogging;

    @SuppressWarnings("unchecked")
    public WiredWorldCommonConfig(ModConfigSpec.Builder builder) {
        builder.push("docker");
        dockerEndpoint = builder
                .comment("Docker engine endpoint; unix://, tcp:// or npipe://")
                .define("endpoint", defaultEndpoint());
        dockerConnectTimeoutMs = builder.defineInRange("connectTimeoutMs", 5000, 100, 600000);
        dockerRequestTimeoutMs = builder.defineInRange("requestTimeoutMs", 30000, 100, 3600000);
        uplinkNetworkName = builder.define("uplinkNetworkName", "wiredworld-uplink");
        builder.pop();

        builder.push("network");
        supernet = builder
                .comment("Supernet for all logical networks; must be a /16")
                .define("supernet", AddressModel.DEFAULT_SUPERNET);
        builder.pop();

        builder.push("chunkloading");
        chunkLoadingEnabled = builder.define("enabled", true);
        maxChunksPerNetwork = builder.defineInRange("maxChunksPerNetwork", 256, 0, 1000000);
        builder.pop();

        builder.push("images");
        computerDefaultImage = builder.define("computerDefault", "alpine:latest");
        computerAllowOverride = builder.define("computerAllowOverride", true);
        allowExternalRegistries = builder.define("allowExternalRegistries", true);
        builder.pop();

        builder.push("resources");
        defaultCpuLimit = builder.comment("0 = unlimited").defineInRange("defaultCpuLimit", 0L, 0L, 1024L);
        defaultMemoryMb = builder.comment("0 = unlimited").defineInRange("defaultMemoryMb", 0L, 0L, 1048576L);
        defaultPidsLimit = builder.comment("0 = unlimited").defineInRange("defaultPidsLimit", 0L, 0L, 1000000L);
        builder.pop();

        builder.push("lifecycle");
        stopContainersOnServerStop = builder.define("stopContainersOnServerStop", true);
        builder.pop();

        builder.push("security");
        allowPrivilegedProfiles = builder.define("allowPrivilegedProfiles", false);
        builder.pop();

        builder.push("volumes");
        exportDirectory = builder.define("exportDirectory", "wiredworld-exports");
        importDirectory = builder.define("importDirectory", "wiredworld-imports");
        exportIntervalHours = builder.comment("0 = disabled").defineInRange("exportIntervalHours", 24, 0, 24 * 365);
        exportFormat = builder.comment("directory or tar").define("exportFormat", "directory");
        exportCompression = builder.define("exportCompression", "gzip");
        exportCompressionLevel = builder.defineInRange("exportCompressionLevel", 6, 1, 9);
        builder.pop();

        builder.push("browser");
        browserImage = builder.define("image", "selenium/standalone-chromium");
        browserDefaultHomeUrl = builder.define("defaultHomeUrl", "about:blank");
        browserResolutions = (ModConfigSpec.ConfigValue<List<? extends String>>) (ModConfigSpec.ConfigValue<?>) builder
                .defineList("resolutions", List.of("854x480", "1024x576", "1280x720", "1600x900", "1920x1080"),
                        o -> o instanceof String);
        browserDefaultResolution = builder.define("defaultResolution", "1280x720");
        browserMaxFps = builder.defineInRange("maxFps", 15, 1, 60);
        browserColorDepthBits = builder.defineInRange("colorDepthBits", 24, 8, 32);
        browserCpuLimit = builder.defineInRange("cpuLimit", 2L, 0L, 1024L);
        browserMemoryMb = builder.defineInRange("memoryMb", 2048L, 0L, 1048576L);
        browserPidsLimit = builder.defineInRange("pidsLimit", 512L, 0L, 1000000L);
        browserShmMb = builder.defineInRange("shmMb", 2048L, 0L, 65536L);
        // Default true: the admin browser is documented as creative-only available
        // (README), so it must show up in the creative inventory by default.
        enableAdminBrowser = builder.define("enableAdminBrowser", true);
        builder.pop();

        builder.push("monitor");
        monitorImagesDirectory = builder.define("imagesDirectory", "wiredworld-images");
        monitorMaxFps = builder.defineInRange("maxFps", 15, 1, 60);
        monitorColorDepthBits = builder.defineInRange("colorDepthBits", 24, 8, 32);
        builder.pop();

        builder.push("poe");
        enablePoe = builder.define("enablePoe", true);
        poeMaxHops = builder.comment("0 = no forwarding, negative = unlimited")
                .defineInRange("poeMaxHops", 1, -1, 1000);
        builder.pop();

        builder.push("logging");
        debugLogging = builder
                .comment("Write additional debug logs to logs/wiredworld/wiredworld.log")
                .define("debugLogging", false);
        builder.pop();

        spec = builder.build();
    }

    private static String defaultEndpoint() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return "npipe:////./pipe/docker_engine";
        }
        return "unix:///var/run/docker.sock";
    }
}
