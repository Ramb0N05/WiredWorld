package com.wiredworld.blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block entity types: device BE (all configurable blocks), switch BE (MAC table
 * at the primary segment, REQ-BLK-06) and monitor BE (settings at the smallest
 * position of the rectangle, REQ-MON-05).
 */
public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "wiredworld");

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DeviceBlockEntity>> DEVICE =
            //? if >=26.1 {
            BLOCK_ENTITIES.register("device", () -> new BlockEntityType<>(DeviceBlockEntity::new,
                    ModBlocks.COMPUTER.get(), ModBlocks.ROUTER.get(), ModBlocks.MODEM.get(),
                    ModBlocks.BROWSER_COMPUTER.get(), ModBlocks.ADMIN_BROWSER_COMPUTER.get()));
            //?} else {
            /*BLOCK_ENTITIES.register("device", () -> BlockEntityType.Builder.of(DeviceBlockEntity::new,
                    ModBlocks.COMPUTER.get(), ModBlocks.ROUTER.get(), ModBlocks.MODEM.get(),
                    ModBlocks.BROWSER_COMPUTER.get(), ModBlocks.ADMIN_BROWSER_COMPUTER.get()).build(null));
            *///?}

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SwitchBlockEntity>> SWITCH =
            //? if >=26.1 {
            BLOCK_ENTITIES.register("switch", () -> new BlockEntityType<>(SwitchBlockEntity::new,
                    ModBlocks.SWITCH.get(), ModBlocks.POE_SWITCH.get()));
            //?} else {
            /*BLOCK_ENTITIES.register("switch", () -> BlockEntityType.Builder.of(SwitchBlockEntity::new,
                    ModBlocks.SWITCH.get(), ModBlocks.POE_SWITCH.get()).build(null));
            *///?}

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MonitorBlockEntity>> MONITOR =
            //? if >=26.1 {
            BLOCK_ENTITIES.register("monitor", () -> new BlockEntityType<>(MonitorBlockEntity::new,
                    ModBlocks.MONITOR.get()));
            //?} else {
            /*BLOCK_ENTITIES.register("monitor", () -> BlockEntityType.Builder.of(MonitorBlockEntity::new,
                    ModBlocks.MONITOR.get()).build(null));
            *///?}

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
