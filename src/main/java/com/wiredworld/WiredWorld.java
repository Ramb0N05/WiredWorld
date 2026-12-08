package com.wiredworld;

import com.wiredworld.blocks.ModBlockEntities;
import com.wiredworld.blocks.ModBlocks;
import com.wiredworld.config.WiredWorldConfig;
import com.wiredworld.docker.DockerEngineAdapter;
import com.wiredworld.docker.DockerJavaEngineAdapter;
import com.wiredworld.docker.MockDockerEngineAdapter;
import com.wiredworld.items.ModDataComponents;
import com.wiredworld.items.ModItems;
import com.wiredworld.network.ModNetworking;
import com.wiredworld.network.NetworkSimulationManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Main mod class of WiredWorld (modid wiredworld). Registers blocks, items,
 * block entities, data components, configs and payloads, and binds the
 * NetworkSimulationManager to the post server tick (REQ-ARCH-01).
 */
@Mod(WiredWorld.MOD_ID)
public final class WiredWorld {

    public static final String MOD_ID = "wiredworld";

    private static DockerEngineAdapter engineAdapter;

    public WiredWorld(IEventBus modBus, ModContainer container) {
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ModDataComponents.register(modBus);
        ModSounds.register(modBus);
        ModCreativeTabs.register(modBus);
        WiredWorldConfig.register(container);
        ModNetworking.register(modBus);
        modBus.addListener((RegisterGameTestsEvent event) -> {
            for (String suite : new String[]{"BlockMechanicsGameTestSuite", "SimulationGameTestSuite"}) {
                try {
                    Class.forName("com.wiredworld.gametest." + suite)
                            .getMethod("register", RegisterGameTestsEvent.class)
                            .invoke(null, event);
                } catch (ClassNotFoundException ignored) {
                    // gametest classes are not part of the production jar
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            }
        });

        modBus.addListener((net.neoforged.neoforge.registries.RegisterEvent event) -> {
            for (String suite : new String[]{"BlockMechanicsGameTestSuite", "SimulationGameTestSuite"}) {
                try {
                    Class.forName("com.wiredworld.gametest." + suite)
                            .getMethod("registerFunctions", net.neoforged.neoforge.registries.RegisterEvent.class)
                            .invoke(null, event);
                } catch (ClassNotFoundException ignored) {
                    // gametest classes are not part of the production jar
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            }
        });

        NeoForge.EVENT_BUS.addListener(this::onServerTick);
        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        NeoForge.EVENT_BUS.addListener(this::onServerStopping);
    }

    /** Engine adapter: docker-java on servers, mock when the system property is set. */
    public static synchronized DockerEngineAdapter engineAdapter() {
        if (engineAdapter == null) {
            String endpoint = WiredWorldConfig.common != null
                    ? WiredWorldConfig.common.dockerEndpoint.get() : "unix:///var/run/docker.sock";
            if (Boolean.getBoolean("wiredworld.mockDocker")) {
                engineAdapter = new MockDockerEngineAdapter();
            } else {
                engineAdapter = new DockerJavaEngineAdapter(endpoint);
            }
        }
        return engineAdapter;
    }

    public static synchronized void setEngineAdapter(DockerEngineAdapter adapter) {
        engineAdapter = adapter;
    }

    private void onServerTick(ServerTickEvent.Post event) {
        NetworkSimulationManager.get(event.getServer(), engineAdapter()).onServerTick();
    }

    private void onServerStarted(ServerStartedEvent event) {
        NetworkSimulationManager.get(event.getServer(), engineAdapter());
    }

    private void onServerStopping(ServerStoppingEvent event) {
        if (WiredWorldConfig.common != null
                && WiredWorldConfig.common.stopContainersOnServerStop.get()) {
            NetworkSimulationManager.get(event.getServer(), engineAdapter()).onServerStopping();
        }
    }
}
