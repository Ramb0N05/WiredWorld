package com.wiredworld.blocks;

import com.wiredworld.core.DeviceRole;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registry of all WiredWorld blocks and block items (REQ-BLK-02 block types). */
public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, "wiredworld");
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, "wiredworld");

    private static final BlockBehaviour.Properties DEVICE_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_BLUE).strength(2.0f).sound(SoundType.METAL)
            .requiresCorrectToolForDrops();
    private static final BlockBehaviour.Properties PASSIVE_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.METAL);
    // Cables are thin Mekanism-style connections: no occlusion so adjacent block
    // faces are not culled (otherwise you would see into a void next to cables).
    private static final BlockBehaviour.Properties CABLE_PROPS = BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.METAL).noOcclusion();

    public static final DeferredHolder<Block, ? extends Block> COMPUTER =
            BLOCKS.register("computer", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.COMPUTER));
    public static final DeferredHolder<Block, ? extends Block> ROUTER =
            BLOCKS.register("router", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.ROUTER));
    public static final DeferredHolder<Block, ? extends Block> SWITCH =
            BLOCKS.register("switch", () -> new SwitchBlock(PASSIVE_PROPS, false));
    public static final DeferredHolder<Block, ? extends Block> MODEM =
            BLOCKS.register("modem", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.MODEM));
    public static final DeferredHolder<Block, ? extends Block> NETWORK_CABLE =
            BLOCKS.register("network_cable", () -> new CableBlock(CABLE_PROPS));
    public static final DeferredHolder<Block, ? extends Block> BROWSER_COMPUTER =
            BLOCKS.register("browser_computer", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.BROWSER));
    public static final DeferredHolder<Block, ? extends Block> ADMIN_BROWSER_COMPUTER =
            BLOCKS.register("admin_browser_computer", () -> new DeviceBlock(DEVICE_PROPS, DeviceRole.ADMIN_BROWSER));
    public static final DeferredHolder<Block, ? extends Block> POE_INJECTOR =
            BLOCKS.register("poe_injector", () -> new PoeInjectorBlock(PASSIVE_PROPS));
    public static final DeferredHolder<Block, ? extends Block> POE_SWITCH =
            BLOCKS.register("poe_switch", () -> new SwitchBlock(PASSIVE_PROPS, true));
    public static final DeferredHolder<Block, ? extends Block> POE_EXTRACTOR =
            BLOCKS.register("poe_extractor", () -> new PoeExtractorBlock(PASSIVE_PROPS));
    public static final DeferredHolder<Block, ? extends Block> MONITOR =
            BLOCKS.register("monitor", () -> new MonitorBlock(PASSIVE_PROPS));
    public static final DeferredHolder<Block, ? extends Block> MONITOR_CABLE =
            BLOCKS.register("monitor_cable", () -> new MonitorCableBlock(CABLE_PROPS));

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
        ITEMS.register(block.getId().getPath(),
                () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
