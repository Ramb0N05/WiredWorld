package com.wiredworld.blocks;

import com.wiredworld.core.DeviceRole;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registry of all WiredWorld blocks and block items (REQ-BLK-02 block types). */
public final class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks("wiredworld");
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems("wiredworld");

    private static BlockBehaviour.Properties deviceProps(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_BLUE).strength(2.0f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties passiveProps(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.METAL);
    }

    // Cables are thin Mekanism-style connections: no occlusion so adjacent block
    // faces are not culled (otherwise you would see into a void next to cables).
    private static BlockBehaviour.Properties cableProps(BlockBehaviour.Properties p) {
        return passiveProps(p).noOcclusion();
    }

    public static final DeferredHolder<Block, ? extends Block> COMPUTER =
            BLOCKS.registerBlock("computer", p -> new DeviceBlock(p, DeviceRole.COMPUTER), ModBlocks::deviceProps);
    public static final DeferredHolder<Block, ? extends Block> ROUTER =
            BLOCKS.registerBlock("router", p -> new DeviceBlock(p, DeviceRole.ROUTER), ModBlocks::deviceProps);
    public static final DeferredHolder<Block, ? extends Block> SWITCH =
            BLOCKS.registerBlock("switch", p -> new SwitchBlock(p, false), ModBlocks::passiveProps);
    public static final DeferredHolder<Block, ? extends Block> MODEM =
            BLOCKS.registerBlock("modem", p -> new DeviceBlock(p, DeviceRole.MODEM), ModBlocks::deviceProps);
    public static final DeferredHolder<Block, ? extends Block> NETWORK_CABLE =
            BLOCKS.registerBlock("network_cable", CableBlock::new, ModBlocks::cableProps);
    public static final DeferredHolder<Block, ? extends Block> BROWSER_COMPUTER =
            BLOCKS.registerBlock("browser_computer", p -> new DeviceBlock(p, DeviceRole.BROWSER), ModBlocks::deviceProps);
    public static final DeferredHolder<Block, ? extends Block> ADMIN_BROWSER_COMPUTER =
            BLOCKS.registerBlock("admin_browser_computer", p -> new DeviceBlock(p, DeviceRole.ADMIN_BROWSER), ModBlocks::deviceProps);
    public static final DeferredHolder<Block, ? extends Block> POE_INJECTOR =
            BLOCKS.registerBlock("poe_injector", PoeInjectorBlock::new, ModBlocks::passiveProps);
    public static final DeferredHolder<Block, ? extends Block> POE_SWITCH =
            BLOCKS.registerBlock("poe_switch", p -> new SwitchBlock(p, true), ModBlocks::passiveProps);
    public static final DeferredHolder<Block, ? extends Block> POE_EXTRACTOR =
            BLOCKS.registerBlock("poe_extractor", PoeExtractorBlock::new, ModBlocks::passiveProps);
    public static final DeferredHolder<Block, ? extends Block> MONITOR =
            BLOCKS.registerBlock("monitor", MonitorBlock::new, ModBlocks::passiveProps);
    public static final DeferredHolder<Block, ? extends Block> MONITOR_CABLE =
            BLOCKS.registerBlock("monitor_cable", MonitorCableBlock::new, ModBlocks::cableProps);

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
        ITEMS.registerSimpleBlockItem(block.getId().getPath(), block);
    }
}
