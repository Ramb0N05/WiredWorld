package com.wiredworld;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Sound events of WiredWorld: computer fan ambience and modem handshake. */
public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, WiredWorld.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> COMPUTER_FAN =
            SOUND_EVENTS.register("computer_fan", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(WiredWorld.MOD_ID, "computer_fan")));
    public static final DeferredHolder<SoundEvent, SoundEvent> MODEM_HANDSHAKE =
            SOUND_EVENTS.register("modem_handshake", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(WiredWorld.MOD_ID, "modem_handshake")));

    private ModSounds() {
    }

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
