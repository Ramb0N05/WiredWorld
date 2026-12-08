package com.wiredworld.items;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Standalone items: copper coil and circuit board intermediates
 * (REQ-STD-12.1, REQ-STD-12.2).
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, "wiredworld");

    public static final DeferredHolder<Item, ? extends Item> COPPER_COIL =
            ITEMS.register("copper_coil", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, ? extends Item> CIRCUIT_BOARD =
            ITEMS.register("circuit_board", () -> new Item(new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
