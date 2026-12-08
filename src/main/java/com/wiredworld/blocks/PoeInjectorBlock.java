package com.wiredworld.blocks;

//? if <26.1 {
/*import com.mojang.serialization.MapCodec;
*///?}

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * PoE injector (REQ-ENR-06): no docker equivalent, no network function, no
 * address; injects a PoE signal into all connected cable networks when a
 * redstone or FE signal is present on an input side.
 */
public class PoeInjectorBlock extends Block {

//? if <26.1 {
    /*public static final MapCodec<PoeInjectorBlock> CODEC = simpleCodec(PoeInjectorBlock::new);
*///?}

    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public PoeInjectorBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }


    //? if <26.1 {
    /*@Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }
    *///?}

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }
}
