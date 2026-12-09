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
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
//? if <26.1 {
/*import net.neoforged.neoforge.energy.IEnergyStorage;
*///?}
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
//? if >=26.1 {
import net.neoforged.neoforge.transfer.energy.EmptyEnergyHandler;
//?}

/**
 * Main mod class of WiredWorld (modid wiredworld). Registers blocks, items,
 * block entities, data components, configs and payloads, and binds the
 * NetworkSimulationManager to the post server tick (REQ-ARCH-01).
 */
@Mod(WiredWorld.MOD_ID)
public final class WiredWorld {

    public static final String MOD_ID = "wiredworld";

    private static DockerEngineAdapter engineAdapter;

    /**
     * True when the docker engine adapter is on the classpath, i.e. the full jar
     * is installed and a simulation manager can run. The minimal client jar
     * ships no docker classes, so this returns false there (REQ-GUI-08).
     */
    public static boolean simulationManagerAvailable() {
        try {
            Class.forName("com.wiredworld.docker.DockerJavaEngineAdapter");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public WiredWorld(IEventBus modBus, ModContainer container) {
        ModLog.init();
        ModLog.info("WiredWorld mod construction started");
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

        //? if >=26.1 {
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
        //?}

        registerCapabilities(modBus);

        NeoForge.EVENT_BUS.addListener(this::onServerTick);
        NeoForge.EVENT_BUS.addListener(this::onServerStarted);
        NeoForge.EVENT_BUS.addListener(this::onServerStopping);
    }

    /**
     * Exposes an empty energy handler on all device/passive blocks so Mekanism
     * universal cables recognize them as acceptors and visually connect
     * (soft compat, no Mekanism dependency). The handler accepts nothing.
     */
    //? if >=26.1 {
    private static void registerCapabilities(IEventBus modBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> {
            Block[] blocks = {
                    ModBlocks.COMPUTER.get(), ModBlocks.ROUTER.get(), ModBlocks.SWITCH.get(),
                    ModBlocks.MODEM.get(), ModBlocks.NETWORK_CABLE.get(), ModBlocks.BROWSER_COMPUTER.get(),
                    ModBlocks.ADMIN_BROWSER_COMPUTER.get(), ModBlocks.POE_INJECTOR.get(),
                    ModBlocks.POE_SWITCH.get(), ModBlocks.POE_EXTRACTOR.get(), ModBlocks.MONITOR.get(),
                    ModBlocks.MONITOR_CABLE.get()
            };
            event.registerBlock(Capabilities.Energy.BLOCK,
                    (level, pos, state, blockEntity, side) -> EmptyEnergyHandler.INSTANCE, blocks);
        });
    }
    //?} else {
    /*private static void registerCapabilities(IEventBus modBus) {
        IEnergyStorage dummy = new IEnergyStorage() {
            @Override
            public int receiveEnergy(int toReceive, boolean simulate) {
                return 0;
            }

            @Override
            public int extractEnergy(int toExtract, boolean simulate) {
                return 0;
            }

            @Override
            public int getEnergyStored() {
                return 0;
            }

            @Override
            public int getMaxEnergyStored() {
                return 0;
            }

            @Override
            public boolean canExtract() {
                return false;
            }

            @Override
            public boolean canReceive() {
                return false;
            }
        };
        modBus.addListener((RegisterCapabilitiesEvent event) -> {
            Block[] blocks = {
                    ModBlocks.COMPUTER.get(), ModBlocks.ROUTER.get(), ModBlocks.SWITCH.get(),
                    ModBlocks.MODEM.get(), ModBlocks.NETWORK_CABLE.get(), ModBlocks.BROWSER_COMPUTER.get(),
                    ModBlocks.ADMIN_BROWSER_COMPUTER.get(), ModBlocks.POE_INJECTOR.get(),
                    ModBlocks.POE_SWITCH.get(), ModBlocks.POE_EXTRACTOR.get(), ModBlocks.MONITOR.get(),
                    ModBlocks.MONITOR_CABLE.get()
            };
            event.registerBlock(Capabilities.EnergyStorage.BLOCK,
                    (level, pos, state, blockEntity, side) -> dummy, blocks);
        });
    }
    *///?}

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
        try {
            NetworkSimulationManager.get(event.getServer(), engineAdapter()).onServerTick();
        } catch (Throwable t) {
            ModErrorReporter.report(event.getServer(), "server tick", t);
        }
    }

    private void onServerStarted(ServerStartedEvent event) {
        try {
            NetworkSimulationManager.get(event.getServer(), engineAdapter());
            ModLog.info("server started, simulation manager bound");
        } catch (Throwable t) {
            ModErrorReporter.report(event.getServer(), "server start", t);
        }
    }

    private void onServerStopping(ServerStoppingEvent event) {
        try {
            if (WiredWorldConfig.common != null
                    && WiredWorldConfig.common.stopContainersOnServerStop.get()) {
                NetworkSimulationManager.get(event.getServer(), engineAdapter()).onServerStopping();
            }
            ModLog.info("server stopping");
        } catch (Throwable t) {
            ModErrorReporter.report(event.getServer(), "server stop", t);
        }
    }
}
