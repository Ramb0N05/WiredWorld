package com.wiredworld.network;

import com.wiredworld.WiredWorld;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Custom network payloads (REQ-GUI-02, REQ-GUI-07): GUI open/config actions,
 * terminal IO streams and RFB frame stream. All GUI data is server
 * authoritative and synchronized over these payloads.
 */
public final class ModNetworking {

    public record GuiActionPayload(long blockEntityPos, String action, String value)
            implements CustomPacketPayload {
        public static final Type<GuiActionPayload> TYPE = new Type<>(id("gui_action"));
        public static final StreamCodec<FriendlyByteBuf, GuiActionPayload> STREAM_CODEC =
                StreamCodec.of((buf, p) -> {
                    buf.writeLong(p.blockEntityPos);
                    buf.writeUtf(p.action);
                    buf.writeUtf(p.value);
                }, buf -> new GuiActionPayload(buf.readLong(), buf.readUtf(), buf.readUtf()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record TerminalIoPayload(long sessionId, byte[] data, int rows, int cols, boolean input)
            implements CustomPacketPayload {
        public static final Type<TerminalIoPayload> TYPE = new Type<>(id("terminal_io"));
        public static final StreamCodec<FriendlyByteBuf, TerminalIoPayload> STREAM_CODEC =
                StreamCodec.of((buf, p) -> {
                    buf.writeLong(p.sessionId);
                    buf.writeByteArray(p.data);
                    buf.writeInt(p.rows);
                    buf.writeInt(p.cols);
                    buf.writeBoolean(p.input);
                }, buf -> new TerminalIoPayload(buf.readLong(), buf.readByteArray(), buf.readInt(),
                        buf.readInt(), buf.readBoolean()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record OpenGuiPayload(long blockEntityPos, String screen)
            implements CustomPacketPayload {
        public static final Type<OpenGuiPayload> TYPE = new Type<>(id("open_gui"));
        public static final StreamCodec<FriendlyByteBuf, OpenGuiPayload> STREAM_CODEC =
                StreamCodec.of((buf, p) -> {
                    buf.writeLong(p.blockEntityPos);
                    buf.writeUtf(p.screen);
                }, buf -> new OpenGuiPayload(buf.readLong(), buf.readUtf()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record RfbFramePayload(long sessionId, int x, int y, int width, int height, byte[] pixels)
            implements CustomPacketPayload {
        public static final Type<RfbFramePayload> TYPE = new Type<>(id("rfb_frame"));
        public static final StreamCodec<FriendlyByteBuf, RfbFramePayload> STREAM_CODEC =
                StreamCodec.of((buf, p) -> {
                    buf.writeLong(p.sessionId);
                    buf.writeInt(p.x);
                    buf.writeInt(p.y);
                    buf.writeInt(p.width);
                    buf.writeInt(p.height);
                    buf.writeByteArray(p.pixels);
                }, buf -> new RfbFramePayload(buf.readLong(), buf.readInt(), buf.readInt(), buf.readInt(),
                        buf.readInt(), buf.readByteArray()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    @FunctionalInterface
    public interface OpenGuiHandler {
        void handle(OpenGuiPayload payload);
    }

    public static volatile OpenGuiHandler openGuiHandler = payload -> {
    };

    private ModNetworking() {
    }

    //? if >=26.1 {
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(WiredWorld.MOD_ID, path);
    }
    //?} else {
    /*private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(WiredWorld.MOD_ID, path);
    }
    *///?}

    public static void register(IEventBus modBus) {
        modBus.addListener(ModNetworking::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(WiredWorld.MOD_ID);
        registrar.playToServer(GuiActionPayload.TYPE, GuiActionPayload.STREAM_CODEC, (payload, context) -> {
        });
        //? if >=26.1 {
        registrar.playBidirectional(TerminalIoPayload.TYPE, TerminalIoPayload.STREAM_CODEC, (payload, context) -> {
        }, (payload, context) -> {
        });
        registrar.playBidirectional(RfbFramePayload.TYPE, RfbFramePayload.STREAM_CODEC, (payload, context) -> {
        }, (payload, context) -> {
        });
        //?} else {
        /*registrar.playBidirectional(TerminalIoPayload.TYPE, TerminalIoPayload.STREAM_CODEC, (payload, context) -> {
        });
        registrar.playBidirectional(RfbFramePayload.TYPE, RfbFramePayload.STREAM_CODEC, (payload, context) -> {
        });
        *///?}
        registrar.playToClient(OpenGuiPayload.TYPE, OpenGuiPayload.STREAM_CODEC, (payload, context) ->
                context.enqueueWork(() -> openGuiHandler.handle(payload)));
    }
}
