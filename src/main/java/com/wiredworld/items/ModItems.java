package com.wiredworld.items;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Standalone items: copper coil and circuit board intermediates
 * (REQ-STD-12.1, REQ-STD-12.2).
 */
public final class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems("wiredworld");

    public static final DeferredItem<Item> COPPER_COIL =
            ITEMS.registerSimpleItem("copper_coil", p -> p);
    public static final DeferredItem<Item> CIRCUIT_BOARD =
            ITEMS.registerSimpleItem("circuit_board", p -> p);

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
