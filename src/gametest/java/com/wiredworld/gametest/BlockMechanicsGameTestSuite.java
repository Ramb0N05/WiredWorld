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
        GameTestSupport263.registerTest(event, "cable_adjacency_reverse", BlockMechanicsGameTestSuite::cableAdjacencyReverse);
        GameTestSupport263.registerTest(event, "device_state_properties", BlockMechanicsGameTestSuite::deviceStateProperties);
        GameTestSupport263.registerTest(event, "switch_multiblock_state", BlockMechanicsGameTestSuite::switchMultiblockState);
        GameTestSupport263.registerTest(event, "switch_debug", BlockMechanicsGameTestSuite::switchDebug);
        GameTestSupport263.registerTest(event, "switch_line_forms", BlockMechanicsGameTestSuite::switchLineForms);
        GameTestSupport263.registerTest(event, "switch_l_shape_no_multiblock", BlockMechanicsGameTestSuite::switchLShapeNoMultiblock);
        GameTestSupport263.registerTest(event, "monitor_properties", BlockMechanicsGameTestSuite::monitorProperties);
        GameTestSupport263.registerTest(event, "monitor_rectangle_forms", BlockMechanicsGameTestSuite::monitorRectangleForms);
    }

    public static void registerFunctions(RegisterEvent event) {
        GameTestSupport263.registerFunction(event, "cable_adjacency", BlockMechanicsGameTestSuite::cableAdjacency);
        GameTestSupport263.registerFunction(event, "cable_adjacency_reverse", BlockMechanicsGameTestSuite::cableAdjacencyReverse);
        GameTestSupport263.registerFunction(event, "device_state_properties", BlockMechanicsGameTestSuite::deviceStateProperties);
        GameTestSupport263.registerFunction(event, "switch_multiblock_state", BlockMechanicsGameTestSuite::switchMultiblockState);
        GameTestSupport263.registerFunction(event, "switch_debug", BlockMechanicsGameTestSuite::switchDebug);
        GameTestSupport263.registerFunction(event, "switch_line_forms", BlockMechanicsGameTestSuite::switchLineForms);
        GameTestSupport263.registerFunction(event, "switch_l_shape_no_multiblock", BlockMechanicsGameTestSuite::switchLShapeNoMultiblock);
        GameTestSupport263.registerFunction(event, "monitor_properties", BlockMechanicsGameTestSuite::monitorProperties);
        GameTestSupport263.registerFunction(event, "monitor_rectangle_forms", BlockMechanicsGameTestSuite::monitorRectangleForms);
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
    public static void cableAdjacencyReverse(GameTestHelper helper) {
        BlockPos device = new BlockPos(1, 1, 1);
        BlockPos cable = new BlockPos(2, 1, 1);
        helper.setBlock(device, ModBlocks.COMPUTER.get());
        helper.setBlock(cable, ModBlocks.NETWORK_CABLE.get());
        BlockState state = helper.getBlockState(cable);
        helper.assertTrue(state.getValue(CableBlock.WEST), "cable placed next to a device must connect west");
        helper.assertTrue(!state.getValue(CableBlock.EAST), "cable must not connect east");
        helper.succeed();
    }

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void switchDebug(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 0), ModBlocks.SWITCH.get());
        helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.SWITCH.get());
        helper.setBlock(new BlockPos(1, 1, 2), ModBlocks.SWITCH.get());
        helper.fail("DEBUG " + helper.getBlockState(new BlockPos(1, 1, 0)) + " | "
                + helper.getBlockState(new BlockPos(1, 1, 1)) + " | " + helper.getBlockState(new BlockPos(1, 1, 2)));
    }

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void switchLineForms(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 0), ModBlocks.SWITCH.get());
        helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.SWITCH.get());
        helper.setBlock(new BlockPos(1, 1, 2), ModBlocks.SWITCH.get());
        BlockState primary = helper.getBlockState(new BlockPos(1, 1, 0));
        BlockState middle = helper.getBlockState(new BlockPos(1, 1, 1));
        helper.assertTrue(primary.getValue(SwitchBlock.PRIMARY), "lowest segment is primary");
        helper.assertTrue(primary.getValue(SwitchBlock.LENGTH) == 3, "line of 3 forms length 3");
        helper.assertTrue(!middle.getValue(SwitchBlock.PRIMARY), "middle segment is not primary");
        helper.assertTrue(middle.getValue(SwitchBlock.LENGTH) == 3, "middle segment shares length 3");
        helper.succeed();
    }

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void switchLShapeNoMultiblock(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.SWITCH.get());
        helper.setBlock(new BlockPos(2, 1, 1), ModBlocks.SWITCH.get());
        helper.setBlock(new BlockPos(2, 1, 2), ModBlocks.SWITCH.get());
        for (BlockPos pos : new BlockPos[]{new BlockPos(1, 1, 1), new BlockPos(2, 1, 1), new BlockPos(2, 1, 2)}) {
            BlockState state = helper.getBlockState(pos);
            helper.assertTrue(state.getValue(SwitchBlock.LENGTH) == 1,
                    "L-shape must not form a multiblock at " + pos);
            helper.assertTrue(state.getValue(SwitchBlock.PRIMARY), "each block stays individually primary");
        }
        helper.succeed();
    }

    //? if <26.1 {
    /*@GameTest(template = "empty3x3x3")
    *///?}
    public static void monitorRectangleForms(GameTestHelper helper) {
        helper.setBlock(new BlockPos(1, 1, 1), ModBlocks.MONITOR.get());
        helper.setBlock(new BlockPos(2, 1, 1), ModBlocks.MONITOR.get());
        helper.setBlock(new BlockPos(1, 2, 1), ModBlocks.MONITOR.get());
        helper.setBlock(new BlockPos(2, 2, 1), ModBlocks.MONITOR.get());
        BlockState state = helper.getBlockState(new BlockPos(2, 2, 1));
        helper.assertTrue(state.getValue(MonitorBlock.WIDTH) == 2, "2x2 rectangle has width 2");
        helper.assertTrue(state.getValue(MonitorBlock.HEIGHT) == 2, "2x2 rectangle has height 2");
        helper.assertTrue(state.getValue(MonitorBlock.COLUMN) == 1, "column of (2,2,1) is 1");
        helper.assertTrue(state.getValue(MonitorBlock.ROW) == 1, "row of (2,2,1) is 1");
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
