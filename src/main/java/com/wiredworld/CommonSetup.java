package com.wiredworld;

import com.wiredworld.blocks.ModBlockEntities;
import com.wiredworld.blocks.ModBlocks;
import com.wiredworld.config.WiredWorldConfig;
import com.wiredworld.items.ModDataComponents;
import com.wiredworld.items.ModItems;
import com.wiredworld.network.ModNetworking;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;

/**
 * Registration shared by the full jar and the minimal client jar. Contains no
 * docker references at field/signature level, so it is safe to ship in the
 * docker-free client artifact (REQ-VAR-04/07).
 */
public final class CommonSetup {

    private static boolean registered;

    private CommonSetup() {
    }

    /** Idempotent: the full jar constructs both mod classes on the same bus. */
    public static synchronized void register(IEventBus modBus, ModContainer container) {
        if (registered) {
            return;
        }
        registered = true;
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        ModBlockEntities.register(modBus);
        ModDataComponents.register(modBus);
        ModSounds.register(modBus);
        ModCreativeTabs.register(modBus);
        WiredWorldConfig.register(container);
        ModNetworking.register(modBus);
    }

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
}
