package com.wiredworld.blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * PoE extractor (REQ-ENR-11): draws FE and redstone signals out of exactly one
 * connected PoE cable network; no docker equivalent.
 */
public class PoeExtractorBlock extends Block {

    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public PoeExtractorBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }
}
