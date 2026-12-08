package com.wiredworld;

import com.wiredworld.blocks.ModBlocks;
import com.wiredworld.config.WiredWorldConfig;
import com.wiredworld.items.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Own creative tab with all WiredWorld blocks and items (REQ-STD-04).
 * PoE blocks appear only while [common] enablePoe is active and the admin
 * browser only while [common] enableAdminBrowser is active (REQ-ENR-07.2,
 * REQ-BRW-17).
 */
public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WiredWorld.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WIREDWORLD_TAB =
            CREATIVE_MODE_TABS.register("wiredworld", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.wiredworld"))
                    .icon(() -> new ItemStack(ModBlocks.COMPUTER.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModBlocks.COMPUTER.get());
                        output.accept(ModBlocks.ROUTER.get());
                        output.accept(ModBlocks.SWITCH.get());
                        output.accept(ModBlocks.MODEM.get());
                        output.accept(ModBlocks.NETWORK_CABLE.get());
                        output.accept(ModBlocks.BROWSER_COMPUTER.get());
                        output.accept(ModBlocks.MONITOR.get());
                        output.accept(ModBlocks.MONITOR_CABLE.get());
                        output.accept(ModItems.COPPER_COIL.get());
                        output.accept(ModItems.CIRCUIT_BOARD.get());
                        if (poeEnabled()) {
                            output.accept(ModBlocks.POE_INJECTOR.get());
                            output.accept(ModBlocks.POE_SWITCH.get());
                            output.accept(ModBlocks.POE_EXTRACTOR.get());
                        }
                        if (adminBrowserEnabled()) {
                            output.accept(ModBlocks.ADMIN_BROWSER_COMPUTER.get());
                        }
                    })
                    .build());

    private ModCreativeTabs() {
    }

    private static boolean poeEnabled() {
        try {
            return WiredWorldConfig.common == null || WiredWorldConfig.common.enablePoe.get();
        } catch (IllegalStateException notLoadedYet) {
            return true;
        }
    }

    private static boolean adminBrowserEnabled() {
        try {
            return WiredWorldConfig.common == null || WiredWorldConfig.common.enableAdminBrowser.get();
        } catch (IllegalStateException notLoadedYet) {
            return true;
        }
    }

    public static void register(IEventBus bus) {
        CREATIVE_MODE_TABS.register(bus);
    }
}
