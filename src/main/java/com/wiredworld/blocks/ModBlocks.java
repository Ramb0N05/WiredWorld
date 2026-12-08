package com.wiredworld.blocks;

import com.wiredworld.core.DeviceRole;
//? if <26.1 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registry of all WiredWorld blocks and block items (REQ-BLK-02 block types). */
public final class ModBlocks {

    //? if >=26.1 {
    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks("wiredworld");
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems("wiredworld");
    //?} else {
    /*public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, "wiredworld");
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, "wiredworld");
    *///?}

    //? if <26.1 {
    /*private static final BlockBehaviour.Properties DEVICE_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLUE).strength(2.0f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops();
    private static final BlockBehaviour.Properties PASSIVE_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.METAL);
    *///?}

    // Cables are thin Mekanism-style connections: no occlusion so adjacent block
    // faces are not culled (otherwise you would see into a void next to cables).
    //? if >=26.1 {
    private static BlockBehaviour.Properties deviceProps(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_BLUE).strength(2.0f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties passiveProps(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.METAL);
    }

    private static BlockBehaviour.Properties cableProps(BlockBehaviour.Properties p) {
        return passiveProps(p).noOcclusion();
    }
    //?} else {
    /*private static final BlockBehaviour.Properties CABLE_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.METAL).noOcclusion();
    *///?}

    public static final DeferredHolder<Block, ? extends Block> COMPUTER =
            //? if >=26.1 {
            BLOCKS.registerBlock("computer", p -> new DeviceBlock(p, DeviceRole.COMPUTER), ModBlocks::deviceProps);
            //?} else {
            /*BLOCKS.register("computer", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.COMPUTER));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> ROUTER =
            //? if >=26.1 {
            BLOCKS.registerBlock("router", p -> new DeviceBlock(p, DeviceRole.ROUTER), ModBlocks::deviceProps);
            //?} else {
            /*BLOCKS.register("router", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.ROUTER));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> SWITCH =
            //? if >=26.1 {
            BLOCKS.registerBlock("switch", p -> new SwitchBlock(p, false), ModBlocks::passiveProps);
            //?} else {
            /*BLOCKS.register("switch", () -> new SwitchBlock(PASSIVE_PROPS, false));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> MODEM =
            //? if >=26.1 {
            BLOCKS.registerBlock("modem", p -> new DeviceBlock(p, DeviceRole.MODEM), ModBlocks::deviceProps);
            //?} else {
            /*BLOCKS.register("modem", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.MODEM));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> NETWORK_CABLE =
            //? if >=26.1 {
            BLOCKS.registerBlock("network_cable", CableBlock::new, ModBlocks::cableProps);
            //?} else {
            /*BLOCKS.register("network_cable", () -> new CableBlock(CABLE_PROPS));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> BROWSER_COMPUTER =
            //? if >=26.1 {
            BLOCKS.registerBlock("browser_computer", p -> new DeviceBlock(p, DeviceRole.BROWSER), ModBlocks::deviceProps);
            //?} else {
            /*BLOCKS.register("browser_computer", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.BROWSER));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> ADMIN_BROWSER_COMPUTER =
            //? if >=26.1 {
            BLOCKS.registerBlock("admin_browser_computer", p -> new DeviceBlock(p, DeviceRole.ADMIN_BROWSER), ModBlocks::deviceProps);
            //?} else {
            /*BLOCKS.register("admin_browser_computer", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.ADMIN_BROWSER));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> POE_INJECTOR =
            //? if >=26.1 {
            BLOCKS.registerBlock("poe_injector", PoeInjectorBlock::new, ModBlocks::passiveProps);
            //?} else {
            /*BLOCKS.register("poe_injector", () -> new PoeInjectorBlock(PASSIVE_PROPS));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> POE_SWITCH =
            //? if >=26.1 {
            BLOCKS.registerBlock("poe_switch", p -> new SwitchBlock(p, true), ModBlocks::passiveProps);
            //?} else {
            /*BLOCKS.register("poe_switch", () -> new SwitchBlock(PASSIVE_PROPS, true));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> POE_EXTRACTOR =
            //? if >=26.1 {
            BLOCKS.registerBlock("poe_extractor", PoeExtractorBlock::new, ModBlocks::passiveProps);
            //?} else {
            /*BLOCKS.register("poe_extractor", () -> new PoeExtractorBlock(PASSIVE_PROPS));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> MONITOR =
            //? if >=26.1 {
            BLOCKS.registerBlock("monitor", MonitorBlock::new, ModBlocks::passiveProps);
            //?} else {
            /*BLOCKS.register("monitor", () -> new MonitorBlock(PASSIVE_PROPS));
            *///?}
    public static final DeferredHolder<Block, ? extends Block> MONITOR_CABLE =
            //? if >=26.1 {
            BLOCKS.registerBlock("monitor_cable", MonitorCableBlock::new, ModBlocks::cableProps);
            //?} else {
            /*BLOCKS.register("monitor_cable", () -> new MonitorCableBlock(CABLE_PROPS));
            *///?}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        registerBlockItem(COMPUTER);
        registerBlockItem(ROUTER);
        registerBlockItem(SWITCH);
        registerBlockItem(MODEM);
        registerBlockItem(NETWORK_CABLE);
        registerBlockItem(BROWSER_COMPUTER);
        registerBlockItem(ADMIN_BROWSER_COMPUTER);
        registerBlockItem(POE_INJECTOR);
        registerBlockItem(POE_SWITCH);
        registerBlockItem(POE_EXTRACTOR);
        registerBlockItem(MONITOR);
        registerBlockItem(MONITOR_CABLE);
    }

    private static void registerBlockItem(DeferredHolder<Block, ? extends Block> block) {
        //? if >=26.1 {
        ITEMS.registerSimpleBlockItem(block.getId().getPath(), block);
        //?} else {
        /*ITEMS.register(block.getId().getPath(),
                () -> new BlockItem(block.get(), new Item.Properties()));
        *///?}
    }
}
