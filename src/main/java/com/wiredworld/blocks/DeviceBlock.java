package com.wiredworld.blocks;

import com.wiredworld.WiredWorld;
import com.wiredworld.core.DeviceRole;
import com.wiredworld.network.NetworkSimulationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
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


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ONLINE, ERROR, POWERED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DeviceBlockEntity(pos, state);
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

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
        NetworkSimulationManager.get(ServerLifecycleHooks.getCurrentServer(), WiredWorld.engineAdapter())
                .unregisterDevice(pos.asLong());
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }
}
