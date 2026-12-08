package com.wiredworld.blocks;

//? if <26.1 {
/*import com.mojang.serialization.MapCodec;
*///?}

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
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
}
