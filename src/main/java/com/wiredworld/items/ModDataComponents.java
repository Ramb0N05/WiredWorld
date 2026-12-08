package com.wiredworld.items;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.UUID;

/**
 * Data components carried by device block items (REQ-BLK-07): the identity UUID
 * and, for computers, the volume reference list. Freshly crafted items carry
 * none of them.
 */
public final class ModDataComponents {

    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "wiredworld");

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> IDENTITY =
            COMPONENTS.register("identity", () -> DataComponentType.<UUID>builder()
                    .persistent(Codec.STRING.xmap(UUID::fromString, UUID::toString))
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8.map(UUID::fromString, UUID::toString))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<UUID>>> VOLUME_REFERENCES =
            COMPONENTS.register("volume_references", () -> DataComponentType.<List<UUID>>builder()
                    .persistent(Codec.STRING.listOf().xmap(
                            list -> list.stream().map(UUID::fromString).toList(),
                            list -> list.stream().map(UUID::toString).toList()))
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(
                            list -> list.stream().map(UUID::fromString).toList(),
                            list -> list.stream().map(UUID::toString).toList()))
                    .build());

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }
}
