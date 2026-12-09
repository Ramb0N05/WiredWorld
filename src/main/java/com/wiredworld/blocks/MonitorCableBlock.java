package com.wiredworld.blocks;

//? if <26.1 {
/*import com.mojang.serialization.MapCodec;
*///?}

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
//? if >=26.1 {
import net.minecraft.world.level.redstone.Orientation;
//?}
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Monitor cable: 1:1 connection between exactly one monitor (housing side) and
 * one computer (REQ-BLK-03, REQ-MON-04). Same six booleans as the network
 * cable (REQ-BLK-02).
 */
public class MonitorCableBlock extends Block {

//? if <26.1 {
    /*public static final MapCodec<MonitorCableBlock> CODEC = simpleCodec(MonitorCableBlock::new);
*///?}


    public MonitorCableBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(CableBlock.NORTH, false).setValue(CableBlock.EAST, false)
                .setValue(CableBlock.SOUTH, false).setValue(CableBlock.WEST, false)
                .setValue(CableBlock.UP, false).setValue(CableBlock.DOWN, false));
    }


    //? if <26.1 {
    /*@Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
    *///?}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CableBlock.NORTH, CableBlock.EAST, CableBlock.SOUTH, CableBlock.WEST,
                CableBlock.UP, CableBlock.DOWN);
    }

    public static boolean connectsTo(BlockState neighbor) {
        return neighbor.getBlock() instanceof MonitorCableBlock
                || neighbor.getBlock() instanceof MonitorBlock
                || neighbor.getBlock() instanceof DeviceBlock;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CableBlock.CABLE_SHAPE;
    }

    /**
     * Computes the connection booleans already at placement time so a monitor
     * cable placed directly next to a monitor/device/other cable connects in
     * that direction immediately (bidirectional with neighborChanged/updateShape).
     */
    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(CableBlock.propertyFor(direction),
                    connectsTo(context.getLevel().getBlockState(context.getClickedPos().relative(direction))));
        }
        return state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !state.is(oldState.getBlock())) {
            updateConnections(level, pos);
        }
    }

    //? if >=26.1 {
    @Override
    protected BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level,
                                     net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos,
                                     Direction direction, BlockPos neighborPos, BlockState neighborState,
                                     net.minecraft.util.RandomSource random) {
        return state.setValue(CableBlock.propertyFor(direction), connectsTo(neighborState));
    }
    //?} else {
    /*@Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(CableBlock.propertyFor(direction), connectsTo(neighborState));
    }
    *///?}

    //? if >=26.1 {
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide()) {
            updateConnections(level, pos);
        }
    }
    //?} else {
    /*@Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide()) {
            updateConnections(level, pos);
        }
    }
    *///?}

    /**
     * Recomputes the six connection booleans from the current neighbors so the
     * monitor cable connects in both directions (cable placed next to an
     * existing cable/monitor/device, or device placed next to the cable).
     * The state write uses UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE only (no
     * UPDATE_NEIGHBORS) so cable updates cannot cascade into a chained
     * neighbor update storm ("Too many chained neighbor updates").
     */
    private static void updateConnections(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof MonitorCableBlock)) {
            return;
        }
        BlockState updated = state;
        for (Direction direction : Direction.values()) {
            updated = updated.setValue(CableBlock.propertyFor(direction),
                    connectsTo(level.getBlockState(pos.relative(direction))));
        }
        if (!updated.equals(state)) {
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
