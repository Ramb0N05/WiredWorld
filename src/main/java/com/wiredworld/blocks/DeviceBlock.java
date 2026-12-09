package com.wiredworld.blocks;

//? if <26.1 {
/*import com.mojang.serialization.MapCodec;
*///?}

import com.wiredworld.ModSounds;
import com.wiredworld.WiredWorld;
import com.wiredworld.core.DeviceRole;
import com.wiredworld.network.ModNetworking;
import com.wiredworld.network.NetworkSimulationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.UUID;

/**
 * Base class for computer, router, modem, browser and admin browser blocks.
 * Carries the state properties online, error and powered (REQ-BLK-02) and
 * registers/unregisters the device at the simulation manager on
 * placement/removal (REQ-ARCH-03).
 */
public class DeviceBlock extends Block implements EntityBlock {

    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final BooleanProperty ERROR = BooleanProperty.create("error");
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

//? if <26.1 {
    /*public static final MapCodec<DeviceBlock> CODEC = simpleCodec(props -> new DeviceBlock(props, DeviceRole.COMPUTER));
*///?}


    private final DeviceRole role;

    public DeviceBlock(BlockBehaviour.Properties properties, DeviceRole role) {
        super(properties);
        this.role = role;
        registerDefaultState(stateDefinition.any()
                .setValue(ONLINE, false).setValue(ERROR, false).setValue(POWERED, false));
    }

    public DeviceRole role() {
        return role;
    }


    //? if <26.1 {
    /*@Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
    *///?}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ONLINE, ERROR, POWERED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeviceBlockEntity(pos, state);
    }

    /** Right click opens the device GUI on the client (REQ-GUI-03 to REQ-GUI-06). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer,
                    new ModNetworking.OpenGuiPayload(pos.asLong(), screenId()));
            com.wiredworld.ModLog.info("opened " + screenId() + " GUI at " + pos + " for " + player.getName().getString());
            if (role == DeviceRole.MODEM) {
                level.playSound(null, pos, ModSounds.MODEM_HANDSHAKE.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private String screenId() {
        return switch (role) {
            case COMPUTER -> "computer";
            case ROUTER -> "router";
            case MODEM -> "modem";
            case BROWSER, ADMIN_BROWSER -> "browser";
        };
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (level.isClientSide() || ServerLifecycleHooks.getCurrentServer() == null) {
            return;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof DeviceBlockEntity device) {
            NetworkSimulationManager nsm = NetworkSimulationManager.get(
                    ServerLifecycleHooks.getCurrentServer(), WiredWorld.engineAdapter());
            nsm.registerDevice(pos.asLong(), device.networkId(), device.deviceId(),
                    device.identity() != null ? device.identity() : UUID.randomUUID(), role, true);
        }
    }

    //? if >=26.1 {
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
        NetworkSimulationManager.get(ServerLifecycleHooks.getCurrentServer(), WiredWorld.engineAdapter())
                .unregisterDevice(pos.asLong());
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }
    //?} else {
    /*@Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide() && !state.is(newState.getBlock()) && ServerLifecycleHooks.getCurrentServer() != null) {
            NetworkSimulationManager.get(ServerLifecycleHooks.getCurrentServer(), WiredWorld.engineAdapter())
                    .unregisterDevice(pos.asLong());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    *///?}
}
