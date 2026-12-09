package com.wiredworld;

import net.minecraft.core.registries.Registries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sound events of WiredWorld: computer fan loop, modem handshake and power-on beep. */
public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, WiredWorld.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> COMPUTER_FAN =
            SOUND_EVENTS.register("computer_fan", () -> SoundEvent.createVariableRangeEvent(
                    id("computer_fan")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MODEM_HANDSHAKE =
            SOUND_EVENTS.register("modem_handshake", () -> SoundEvent.createVariableRangeEvent(
                    id("modem_handshake")));
    public static final DeferredHolder<SoundEvent, SoundEvent> POWER_ON_BEEP =
            SOUND_EVENTS.register("power_on_beep", () -> SoundEvent.createVariableRangeEvent(
                    id("power_on_beep")));

    private ModSounds() {
    }

    //? if >=26.1 {
    private static net.minecraft.resources.Identifier id(String path) {
        return net.minecraft.resources.Identifier.fromNamespaceAndPath(WiredWorld.MOD_ID, path);
    }
    //?} else {
    /*private static net.minecraft.resources.ResourceLocation id(String path) {
        return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(WiredWorld.MOD_ID, path);
    }
    *///?}

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
