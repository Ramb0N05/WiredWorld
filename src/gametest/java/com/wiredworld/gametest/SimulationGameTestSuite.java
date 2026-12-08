package com.wiredworld.gametest;

import com.wiredworld.blocks.DeviceBlock;
import com.wiredworld.blocks.ModBlocks;
import com.wiredworld.blocks.SwitchBlock;
import com.wiredworld.network.NetworkSimulationManager;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Simulation GameTest suite: manager singleton, device registration and state
 * signals, switch island behavior, passive blocks (REQ-ARCH-01/03, REQ-BLK-13/14,
 * REQ-NET-12, REQ-ENR-03/04/08).
 */
public final class SimulationGameTestSuite {

    private SimulationGameTestSuite() {
    }

    public static void register(RegisterGameTestsEvent event) {
        GameTestSupport263.registerTest(event, "manager_singleton", SimulationGameTestSuite::managerSingleton);
        GameTestSupport263.registerTest(event, "device_registration", SimulationGameTestSuite::deviceRegistration);
        GameTestSupport263.registerTest(event, "device_state_signals", SimulationGameTestSuite::deviceStateSignals);
        GameTestSupport263.registerTest(event, "passive_blocks_no_container", SimulationGameTestSuite::passiveBlocksNoContainer);
        GameTestSupport263.registerTest(event, "switch_logical_isolation", SimulationGameTestSuite::switchLogicalIsolation);
    }

    public static void registerFunctions(RegisterEvent event) {
        GameTestSupport263.registerFunction(event, "manager_singleton", SimulationGameTestSuite::managerSingleton);
        GameTestSupport263.registerFunction(event, "device_registration", SimulationGameTestSuite::deviceRegistration);
        GameTestSupport263.registerFunction(event, "device_state_signals", SimulationGameTestSuite::deviceStateSignals);
        GameTestSupport263.registerFunction(event, "passive_blocks_no_container", SimulationGameTestSuite::passiveBlocksNoContainer);
        GameTestSupport263.registerFunction(event, "switch_logical_isolation", SimulationGameTestSuite::switchLogicalIsolation);
    }

    public static void managerSingleton(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        Object a = NetworkSimulationManager.get(server, com.wiredworld.WiredWorld.engineAdapter());
        Object b = NetworkSimulationManager.get(server, com.wiredworld.WiredWorld.engineAdapter());
        helper.assertTrue(a == b, "manager must be a per-server singleton");
        helper.succeed();
    }

    public static void deviceRegistration(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.COMPUTER.get());
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) != null, "device block entity must be created");
            helper.succeed();
        });
    }

    public static void deviceStateSignals(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.COMPUTER.get());
        BlockState state = helper.getBlockState(pos);
        helper.assertTrue(!state.getValue(DeviceBlock.ONLINE), "fresh device offline");
        helper.assertTrue(!state.getValue(DeviceBlock.ERROR), "fresh device no error");
        helper.succeed();
    }

    public static void passiveBlocksNoContainer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.NETWORK_CABLE.get());
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) == null, "passive cable has no block entity");
        helper.succeed();
    }

    public static void switchLogicalIsolation(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.SWITCH.get());
        BlockState state = helper.getBlockState(pos);
        helper.assertTrue(state.getValue(SwitchBlock.PRIMARY), "single switch is primary");
        helper.assertTrue(!state.getValue(SwitchBlock.POWERED), "unpowered switch not powered");
        helper.succeed();
    }
}
