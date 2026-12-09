package com.wiredworld.blocks;

//? if <26.1 {
/*import com.mojang.serialization.MapCodec;
*///?}

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Network cable block. Carries exactly the six connection booleans
 * north/east/south/west/up/down (REQ-BLK-02) and connects only to orthogonally
 * adjacent cable, switch, PoE, device or monitor blocks (REQ-BLK-03).
 */
public class CableBlock extends Block {

//? if <26.1 {
    /*public static final MapCodec<CableBlock> CODEC = simpleCodec(CableBlock::new);
*///?}


    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty DOWN = BooleanProperty.create("down");

    /** Mekanism-style thin cable core (6..10 px), not a full block. */
    public static final VoxelShape CABLE_SHAPE = Shapes.box(6 / 16.0, 6 / 16.0, 6 / 16.0, 10 / 16.0, 10 / 16.0, 10 / 16.0);

    public CableBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
                .setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
    }


    //? if <26.1 {
    /*@Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
    *///?}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    public static boolean connectsTo(BlockState neighbor) {
        return neighbor.getBlock() instanceof CableBlock
                || neighbor.getBlock() instanceof SwitchBlock
                || neighbor.getBlock() instanceof PoeInjectorBlock
                || neighbor.getBlock() instanceof PoeExtractorBlock
                || neighbor.getBlock() instanceof DeviceBlock
                || neighbor.getBlock() instanceof MonitorBlock
                || isMekanismCable(neighbor);
    }

    /** Soft compat: also connect to Mekanism cable blocks without a hard dependency. */
    public static boolean isMekanismCable(BlockState state) {
        //? if >=26.1 {
        Identifier key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        //?} else {
        /*ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        *///?}
        return key.getNamespace().equals("mekanism") && key.getPath().contains("cable");
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return CABLE_SHAPE;
    }

    /**
     * Computes the connection booleans already at placement time so a cable
     * placed directly next to a device/monitor/other cable connects in that
     * direction immediately (bidirectional with neighborChanged/updateShape).
     */
    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(propertyFor(direction),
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
        return state.setValue(propertyFor(direction), connectsTo(neighborState));
    }
    //?} else {
    /*@Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.setValue(propertyFor(direction), connectsTo(neighborState));
    }
    *///?}

    public static BooleanProperty propertyFor(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
    }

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
     * cable connects in both directions: whether the cable was placed next to
     * an existing cable/device or the device was placed next to the cable.
     * The state write uses UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE only (no
     * UPDATE_NEIGHBORS) so cable updates cannot cascade into a chained
     * neighbor update storm ("Too many chained neighbor updates").
     */
    private static void updateConnections(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CableBlock)) {
            return;
        }
        BlockState updated = state;
        for (Direction direction : Direction.values()) {
            updated = updated.setValue(propertyFor(direction),
                    connectsTo(level.getBlockState(pos.relative(direction))));
        }
        if (!updated.equals(state)) {
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
