package com.wiredworld.blocks;

//? if <26.1 {
/*import com.mojang.serialization.MapCodec;
*///?}

import com.wiredworld.network.ModNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
//? if >=26.1 {
import net.minecraft.world.level.redstone.Orientation;
//?}
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Switch block, also base of the PoE switch variant. Multiblock along one axis
 * with cross sections 1x1xN, 1xNx1, Nx1x1, N in 1..8 (REQ-BLK-04, REQ-BLK-05).
 * Properties: axis, length, primary, powered (REQ-BLK-02).
 */
public class SwitchBlock extends Block implements EntityBlock {

//? if <26.1 {
    /*public static final MapCodec<SwitchBlock> CODEC = simpleCodec(props -> new SwitchBlock(props, false));
*///?}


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


    //? if <26.1 {
    /*@Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
    *///?}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, LENGTH, PRIMARY, POWERED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PRIMARY) ? new SwitchBlockEntity(pos, state) : null;
    }

    /** Right click opens the MAC table GUI on the client (REQ-GUI-06). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer,
                    new ModNetworking.OpenGuiPayload(pos.asLong(), "switch"));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) {
            updateMultiblock(level, pos);
        }
    }

    //? if >=26.1 {
    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        for (Direction.Axis axis : Direction.Axis.values()) {
            updateMultiblock(level, pos.relative(axis, 1));
            updateMultiblock(level, pos.relative(axis, -1));
        }
    }
    //?} else {
    /*@Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!level.isClientSide() && !state.is(newState.getBlock())) {
            for (Direction.Axis axis : Direction.Axis.values()) {
                updateMultiblock(level, pos.relative(axis, 1));
                updateMultiblock(level, pos.relative(axis, -1));
            }
        }
    }
    *///?}

    //? if >=26.1 {
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   Orientation orientation, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, orientation, movedByPiston);
        if (!level.isClientSide()) {
            updateMultiblock(level, pos);
        }
    }
    //?} else {
    /*@Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide()) {
            updateMultiblock(level, pos);
        }
    }
    *///?}

    /**
     * Forms or dissolves the switch multiblock (REQ-BLK-04/05): a multiblock
     * forms only when the connected same-variant switches are an exact straight
     * line of 2..8 blocks along one axis; every other shape (L, T, plane, line
     * longer than 8) stays without multiblock and each block remains usable on
     * its own. The segment with the lowest coordinate along the axis is the
     * primary and carries LENGTH; all segments share one unified texture via
     * the single-variant blockstate. State writes use UPDATE_CLIENTS |
     * UPDATE_KNOWN_SHAPE only (no UPDATE_NEIGHBORS) so the update cannot
     * cascade into a chained neighbor update storm. A freshly formed valid
     * multiblock is confirmed with sound and particles like Mekanism
     * multiblocks.
     */
    private void updateMultiblock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        System.err.println("WWDEBUG updateMultiblock at " + pos + " state=" + state);
        if (!(state.getBlock() instanceof SwitchBlock)) {
            return;
        }
        List<BlockPos> component = collectComponent(level, pos);
        Direction.Axis lineAxis = straightLineAxis(component);
        if (lineAxis != null && component.size() > 1 && component.size() <= 8) {
            component.sort((a, b) -> {
                int c = Integer.compare(coordinate(a, lineAxis), coordinate(b, lineAxis));
                return c != 0 ? c : a.compareTo(b);
            });
            BlockPos primary = component.get(0);
            int oldLength = level.getBlockState(primary).getValue(LENGTH);
            for (BlockPos segment : component) {
                applySegment(level, segment, lineAxis, component.size(), segment.equals(primary));
            }
            if (oldLength < component.size()) {
                confirmFormation(level, primary, component.size(), lineAxis);
            }
        } else {
            for (BlockPos segment : component) {
                applySegment(level, segment, state.getValue(AXIS), 1, true);
            }
        }
    }

    /** Flood fill of all orthogonally connected same-variant switch blocks. */
    private List<BlockPos> collectComponent(Level level, BlockPos start) {
        List<BlockPos> component = new ArrayList<>();
        List<BlockPos> queue = new ArrayList<>();
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        queue.add(start.immutable());
        seen.add(start.immutable());
        while (!queue.isEmpty()) {
            BlockPos cursor = queue.remove(queue.size() - 1);
            if (!isSameVariant(level.getBlockState(cursor))) {
                continue;
            }
            component.add(cursor);
            for (Direction direction : Direction.values()) {
                BlockPos next = cursor.relative(direction);
                if (seen.add(next)) {
                    queue.add(next.immutable());
                }
            }
        }
        return component;
    }

    /**
     * Returns the axis along which the component is a straight line, or null
     * when the shape is not a single straight line (L/T/plane/3D blob).
     */
    private static Direction.Axis straightLineAxis(List<BlockPos> component) {
        if (component.size() < 2) {
            return null;
        }
        BlockPos first = component.get(0);
        int varying = 0;
        Direction.Axis axis = null;
        for (Direction.Axis candidate : Direction.Axis.values()) {
            int coord = coordinate(first, candidate);
            for (BlockPos p : component) {
                if (coordinate(p, candidate) != coord) {
                    if (axis != null) {
                        return null; // varies along two axes -> not a line
                    }
                    axis = candidate;
                    varying++;
                }
            }
        }
        return varying == 1 ? axis : null;
    }

    private static int coordinate(BlockPos pos, Direction.Axis axis) {
        return switch (axis) {
            case X -> pos.getX();
            case Y -> pos.getY();
            case Z -> pos.getZ();
        };
    }

    private boolean isSameVariant(BlockState state) {
        return state.getBlock() instanceof SwitchBlock other && other.poeVariant() == poeVariant;
    }

    private void applySegment(Level level, BlockPos pos, Direction.Axis axis, int length, boolean primary) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof SwitchBlock)) {
            return;
        }
        BlockState updated = state.setValue(AXIS, axis).setValue(LENGTH, length).setValue(PRIMARY, primary);
        if (!updated.equals(state)) {
            // No UPDATE_NEIGHBORS: keeps the neighbor update chain bounded.
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        if (!primary && level.getBlockEntity(pos) != null) {
            level.removeBlockEntity(pos);
        }
    }

    /** Mekanism-style formation confirmation: sound plus particles at the primary segment. */
    private void confirmFormation(Level level, BlockPos primary, int length, Direction.Axis axis) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, primary, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.0f);
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    primary.getX() + 0.5, primary.getY() + 0.5, primary.getZ() + 0.5,
                    12, 0.4, 0.4, 0.4, 0.05);
        }
    }
}
