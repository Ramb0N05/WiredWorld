package com.wiredworld.gametest;

import com.wiredworld.blocks.CableBlock;
import com.wiredworld.blocks.DeviceBlock;
import com.wiredworld.blocks.ModBlocks;
import com.wiredworld.blocks.MonitorBlock;
import com.wiredworld.blocks.SwitchBlock;
import net.minecraft.core.BlockPos;
//? if <26.1 {
/*import net.minecraft.gametest.framework.GameTest;
*///?}
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
//? if >=26.1 {
import net.neoforged.neoforge.registries.RegisterEvent;
//?} else {
/*import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
*///?}

/**
 * Block mechanics GameTest suite (REQ-TST-04): placement, cable adjacency,
 * switch and monitor state properties. Runs with the mock docker adapter.
 */
//? if <26.1 {
/*@GameTestHolder("wiredworld")
@PrefixGameTestTemplate(false)
*///?}
public final class BlockMechanicsGameTestSuite {

    private BlockMechanicsGameTestSuite() {
    }

    //? if >=26.1 {
    public static void register(RegisterGameTestsEvent event) {
        GameTestSupport263.registerTest(event, "cable_adjacency", BlockMechanicsGameTestSuite::cableAdjacency);
        GameTestSupport263.registerTest(event, "device_state_properties", BlockMechanicsGameTestSuite::deviceStateProperties);
        GameTestSupport263.registerTest(event, "switch_multiblock_state", BlockMechanicsGameTestSuite::switchMultiblockState);
        GameTestSupport263.registerTest(event, "monitor_properties", BlockMechanicsGameTestSuite::monitorProperties);
    }

    public static void registerFunctions(RegisterEvent event) {
        GameTestSupport263.registerFunction(event, "cable_adjacency", BlockMechanicsGameTestSuite::cableAdjacency);
        GameTestSupport263.registerFunction(event, "device_state_properties", BlockMechanicsGameTestSuite::deviceStateProperties);
        GameTestSupport263.registerFunction(event, "switch_multiblock_state", BlockMechanicsGameTestSuite::switchMultiblockState);
        GameTestSupport263.registerFunction(event, "monitor_properties", BlockMechanicsGameTestSuite::monitorProperties);
    }
    //?} else {
    /*public static void register(RegisterGameTestsEvent event) {
        event.register(BlockMechanicsGameTestSuite.class);
    }
    *///?}

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void cableAdjacency(GameTestHelper helper) {
        BlockPos cable = new BlockPos(1, 1, 1);
        BlockPos device = new BlockPos(2, 1, 1);
        helper.setBlock(cable, ModBlocks.NETWORK_CABLE.get());
        helper.setBlock(device, ModBlocks.COMPUTER.get());
        BlockState state = helper.getBlockState(cable);
        helper.assertTrue(state.getValue(CableBlock.EAST), "cable must connect east to the device");
        helper.assertTrue(!state.getValue(CableBlock.WEST), "cable must not connect west");
        helper.succeed();
    }

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void deviceStateProperties(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.COMPUTER.get());
        BlockState state = helper.getBlockState(pos);
        helper.assertTrue(!state.getValue(DeviceBlock.ONLINE), "fresh device is not online");
        helper.assertTrue(!state.getValue(DeviceBlock.ERROR), "fresh device has no error");
        helper.assertTrue(!state.getValue(DeviceBlock.POWERED), "fresh device is not powered");
        helper.succeed();
    }

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void switchMultiblockState(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SWITCH.get());
        BlockState state = helper.getBlockState(pos);
        helper.assertTrue(state.getValue(SwitchBlock.PRIMARY), "single segment is primary");
        helper.assertTrue(state.getValue(SwitchBlock.LENGTH) == 1, "length is 1");
        helper.succeed();
    }

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void monitorProperties(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.MONITOR.get());
        BlockState state = helper.getBlockState(pos);
        helper.assertTrue(state.getValue(MonitorBlock.WIDTH) == 1, "width 1");
        helper.assertTrue(state.getValue(MonitorBlock.HEIGHT) == 1, "height 1");
        helper.succeed();
    }
}
