package com.wiredworld.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Switch block, also base of the PoE switch variant. Multiblock along one axis
 * with cross sections 1x1xN, 1xNx1, Nx1x1, N in 1..8 (REQ-BLK-04, REQ-BLK-05).
 * Properties: axis, length, primary, powered (REQ-BLK-02).
 */
public class SwitchBlock extends Block implements EntityBlock {

    public static final MapCodec<SwitchBlock> CODEC = simpleCodec(props -> new SwitchBlock(props, false));

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final IntegerProperty LENGTH = IntegerProperty.create("length", 1, 8);
    public static final BooleanProperty PRIMARY = BooleanProperty.create("primary");
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    private final boolean poeVariant;

    public SwitchBlock(BlockBehaviour.Properties properties, boolean poeVariant) {
        super(properties);
        this.poeVariant = poeVariant;
        registerDefaultState(stateDefinition.any()
                .setValue(AXIS, Direction.Axis.Y).setValue(LENGTH, 1)
                .setValue(PRIMARY, true).setValue(POWERED, false));
    }

    public boolean poeVariant() {
        return poeVariant;
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, LENGTH, PRIMARY, POWERED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PRIMARY) ? new SwitchBlockEntity(pos, state) : null;
    }
}
