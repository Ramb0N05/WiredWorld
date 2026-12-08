package com.wiredworld.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Monitor block (REQ-MON-01 to REQ-MON-03): five housing sides plus one screen
 * side; forms a multiblock when the connected same-facing monitors form an
 * exact rectangle (REQ-MON-02). Properties: facing, width, height, column, row
 * (REQ-BLK-02).
 */
public class MonitorBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public static final MapCodec<MonitorBlock> CODEC = simpleCodec(MonitorBlock::new);

    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty WIDTH = IntegerProperty.create("width", 1, 8);
    public static final IntegerProperty HEIGHT = IntegerProperty.create("height", 1, 8);
    public static final IntegerProperty COLUMN = IntegerProperty.create("column", 0, 7);
    public static final IntegerProperty ROW = IntegerProperty.create("row", 0, 7);

    public MonitorBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH).setValue(WIDTH, 1).setValue(HEIGHT, 1)
                .setValue(COLUMN, 0).setValue(ROW, 0));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WIDTH, HEIGHT, COLUMN, ROW);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MonitorBlockEntity(pos, state);
    }
}
