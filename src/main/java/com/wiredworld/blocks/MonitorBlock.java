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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
//? if >=26.1 {
import net.minecraft.world.level.redstone.Orientation;
//?}

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Monitor block (REQ-MON-01 to REQ-MON-03): five housing sides plus one screen
 * side; forms a multiblock when the connected same-facing monitors form an
 * exact rectangle (REQ-MON-02). Properties: facing, width, height, column, row
 * (REQ-BLK-02).
 */
public class MonitorBlock extends HorizontalDirectionalBlock implements EntityBlock {

//? if <26.1 {
    /*public static final MapCodec<MonitorBlock> CODEC = simpleCodec(MonitorBlock::new);
*///?}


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


    //? if <26.1 {
    /*@Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }
    *///?}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WIDTH, HEIGHT, COLUMN, ROW);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MonitorBlockEntity(pos, state);
    }

    /** Right click opens the monitor settings GUI on the client (REQ-MON-03). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            PacketDistributor.sendToPlayer(serverPlayer,
                    new ModNetworking.OpenGuiPayload(pos.asLong(), "monitor"));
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
        for (Direction direction : Direction.values()) {
            updateMultiblock(level, pos.relative(direction));
        }
    }
    //?} else {
    /*@Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!level.isClientSide() && !state.is(newState.getBlock())) {
            for (Direction direction : Direction.values()) {
                updateMultiblock(level, pos.relative(direction));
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
     * Forms or dissolves the monitor multiblock (REQ-MON-02): connected
     * monitors with the same facing form a multiblock only when they fill an
     * exact rectangle in the plane perpendicular to the facing (width x
     * height, each 1..8). The block with the smallest position carries the
     * settings block entity; every segment gets WIDTH/HEIGHT/COLUMN/ROW so the
     * whole multiblock renders one continuous texture. State writes use
     * UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE only (no UPDATE_NEIGHBORS) so the
     * update cannot cascade into a chained neighbor update storm.
     */
    private void updateMultiblock(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof MonitorBlock)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        List<BlockPos> component = collectComponent(level, pos, facing);
        int[] bounds = rectangleBounds(component, facing);
        if (bounds != null) {
            int width = bounds[0];
            int height = bounds[1];
            BlockPos primary = component.stream().min(BlockPos::compareTo).orElse(pos);
            BlockState primaryState = level.getBlockState(primary);
            boolean wasMultiblock = primaryState.getValue(WIDTH) == width && primaryState.getValue(HEIGHT) == height;
            for (BlockPos segment : component) {
                int column = horizontalCoordinate(segment, facing) - bounds[2];
                int row = segment.getY() - bounds[3];
                applySegment(level, segment, width, height, column, row, segment.equals(primary));
            }
            if (!wasMultiblock) {
                confirmFormation(level, primary, width, height);
            }
        } else {
            for (BlockPos segment : component) {
                applySegment(level, segment, 1, 1, 0, 0, true);
            }
        }
    }

    private List<BlockPos> collectComponent(Level level, BlockPos start, Direction facing) {
        List<BlockPos> component = new ArrayList<>();
        List<BlockPos> queue = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        queue.add(start.immutable());
        seen.add(start.immutable());
        while (!queue.isEmpty()) {
            BlockPos cursor = queue.remove(queue.size() - 1);
            BlockState cursorState = level.getBlockState(cursor);
            if (!(cursorState.getBlock() instanceof MonitorBlock)
                    || cursorState.getValue(FACING) != facing) {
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
     * Checks whether the component fills an exact rectangle in the plane
     * perpendicular to the facing. Returns {width, height, minHorizontal,
     * minY, minZ} or null when the shape is not a full rectangle.
     */
    private static int[] rectangleBounds(List<BlockPos> component, Direction facing) {
        if (component.isEmpty()) {
            return null;
        }
        boolean northSouth = facing == Direction.NORTH || facing == Direction.SOUTH;
        int fixed = northSouth ? component.get(0).getZ() : component.get(0).getX();
        int minH = Integer.MAX_VALUE;
        int maxH = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        Set<Long> cells = new HashSet<>();
        for (BlockPos p : component) {
            int fixedNow = northSouth ? p.getZ() : p.getX();
            if (fixedNow != fixed) {
                return null;
            }
            int h = horizontalCoordinate(p, facing);
            minH = Math.min(minH, h);
            maxH = Math.max(maxH, h);
            minY = Math.min(minY, p.getY());
            maxY = Math.max(maxY, p.getY());
            if (!cells.add(p.asLong())) {
                return null;
            }
        }
        int width = maxH - minH + 1;
        int height = maxY - minY + 1;
        if (width > 8 || height > 8 || component.size() != width * height) {
            return null;
        }
        return new int[]{width, height, minH, minY, 0};
    }

    private static int horizontalCoordinate(BlockPos pos, Direction facing) {
        boolean northSouth = facing == Direction.NORTH || facing == Direction.SOUTH;
        return northSouth ? pos.getX() : pos.getZ();
    }

    /** Mekanism-style formation confirmation: sound plus particles at the primary segment. */
    private void confirmFormation(Level level, BlockPos primary, int width, int height) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, primary, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.0f);
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    primary.getX() + 0.5, primary.getY() + 0.5, primary.getZ() + 0.5,
                    12, 0.4 * width, 0.4 * height, 0.4, 0.05);
        }
    }

    private void applySegment(Level level, BlockPos pos, int width, int height, int column, int row,
                              boolean primary) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof MonitorBlock)) {
            return;
        }
        BlockState updated = state.setValue(WIDTH, width).setValue(HEIGHT, height)
                .setValue(COLUMN, column).setValue(ROW, row);
        if (!updated.equals(state)) {
            // No UPDATE_NEIGHBORS: keeps the neighbor update chain bounded.
            level.setBlock(pos, updated, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        if (!primary && level.getBlockEntity(pos) != null) {
            level.removeBlockEntity(pos);
        }
    }
}
