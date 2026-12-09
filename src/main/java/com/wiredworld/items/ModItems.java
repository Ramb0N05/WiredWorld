package com.wiredworld.items;

//? if <26.1 {
/*import net.minecraft.core.registries.Registries;
*///?}
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
//? if >=26.1 {
import net.neoforged.neoforge.registries.DeferredItem;
//?} else {
/*import net.neoforged.neoforge.registries.DeferredHolder;
*///?}
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Standalone items: copper coil and circuit board intermediates
 * (REQ-STD-12.1, REQ-STD-12.2).
 */
public final class ModItems {

    //? if >=26.1 {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems("wiredworld");

    public static final DeferredItem<Item> COPPER_COIL =
            ITEMS.registerSimpleItem("copper_coil", p -> p);
    public static final DeferredItem<Item> CIRCUIT_BOARD =
            ITEMS.registerSimpleItem("circuit_board", p -> p);

    /** Display-only item that renders the mod icon; used as the creative tab icon. */
    public static final DeferredItem<Item> TAB_ICON =
            ITEMS.registerSimpleItem("tab_icon", p -> p);
    //?} else {
    /*public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, "wiredworld");

    public static final DeferredHolder<Item, ? extends Item> COPPER_COIL =
            ITEMS.register("copper_coil", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, ? extends Item> CIRCUIT_BOARD =
            ITEMS.register("circuit_board", () -> new Item(new Item.Properties()));

    /** Display-only item that renders the mod icon; used as the creative tab icon. */
    public static final DeferredHolder<Item, ? extends Item> TAB_ICON =
            ITEMS.register("tab_icon", () -> new Item(new Item.Properties()));
    *///?}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
