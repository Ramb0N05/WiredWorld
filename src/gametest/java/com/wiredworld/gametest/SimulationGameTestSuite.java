package com.wiredworld.gametest;

import com.wiredworld.blocks.DeviceBlock;
import com.wiredworld.blocks.ModBlocks;
import com.wiredworld.blocks.SwitchBlock;
import com.wiredworld.network.NetworkSimulationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Simulation GameTest suite: manager singleton, device registration and state
 * signals, switch island behavior, passive blocks (REQ-ARCH-01/03, REQ-BLK-13/14,
 * REQ-NET-12, REQ-ENR-03/04/08).
 */
@GameTestHolder("wiredworld")
@PrefixGameTestTemplate(false)
public final class SimulationGameTestSuite {

    private SimulationGameTestSuite() {
    }

    public static void register(RegisterGameTestsEvent event) {
        event.register(SimulationGameTestSuite.class);
    }

    @GameTest(template = "empty3x3x3")
    public static void managerSingleton(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        Object a = NetworkSimulationManager.get(server, com.wiredworld.WiredWorld.engineAdapter());
        Object b = NetworkSimulationManager.get(server, com.wiredworld.WiredWorld.engineAdapter());
        helper.assertTrue(a == b, "manager must be a per-server singleton");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void deviceRegistration(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.COMPUTER.get());
        helper.assertTrue(helper.getBlockEntity(pos) != null, "device block entity must be created");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void deviceStateSignals(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.COMPUTER.get());
        BlockState state = helper.getBlockState(pos);
        helper.assertTrue(!state.getValue(DeviceBlock.ONLINE), "fresh device offline");
        helper.assertTrue(!state.getValue(DeviceBlock.ERROR), "fresh device no error");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void passiveBlocksNoContainer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.NETWORK_CABLE.get());
        helper.assertTrue(helper.getLevel().getBlockEntity(pos) == null, "passive cable has no block entity");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void switchLogicalIsolation(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SWITCH.get());
        BlockState state = helper.getBlockState(pos);
        helper.assertTrue(state.getValue(SwitchBlock.PRIMARY), "single switch is primary");
        helper.assertTrue(!state.getValue(SwitchBlock.POWERED), "unpowered switch not powered");
        helper.succeed();
    }
}
