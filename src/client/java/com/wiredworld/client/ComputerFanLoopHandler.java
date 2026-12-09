package com.wiredworld.client;

import com.wiredworld.ModSounds;
import com.wiredworld.blocks.DeviceBlock;
import com.wiredworld.core.DeviceRole;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Client-side manager of the seamless computer fan loop (REQ-SND-04): exactly
 * one looping sound instance per loaded, powered computer or browser computer
 * block (not router/switch/modem/monitor). Instances start when the device is
 * powered and stop when it leaves the powered state or the hearing range.
 */
public final class ComputerFanLoopHandler {

    private static final Map<BlockPos, ComputerFanSound> ACTIVE = new HashMap<>();
    private static final double HEARING_RANGE = 16.0;

    private ComputerFanLoopHandler() {
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            stopAll();
            return;
        }
        Set<BlockPos> poweredComputers = new HashSet<>();
        BlockPos playerPos = minecraft.player.blockPosition();
        int centerCx = playerPos.getX() >> 4;
        int centerCz = playerPos.getZ() >> 4;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int cx = centerCx + dx;
                int cz = centerCz + dz;
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                LevelChunk chunk = level.getChunk(cx, cz);
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    BlockState state = blockEntity.getBlockState();
                    if (state.getBlock() instanceof DeviceBlock device
                            && (device.role() == DeviceRole.COMPUTER
                            || device.role() == DeviceRole.BROWSER
                            || device.role() == DeviceRole.ADMIN_BROWSER)
                            && state.getValue(DeviceBlock.POWERED)) {
                        poweredComputers.add(blockEntity.getBlockPos());
                    }
                }
            }
        }
        ACTIVE.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            boolean keep = poweredComputers.contains(pos) && inRange(minecraft, pos);
            if (!keep) {
                entry.getValue().stopLoop();
            }
            return !keep;
        });
        for (BlockPos pos : poweredComputers) {
            if (!ACTIVE.containsKey(pos) && inRange(minecraft, pos)) {
                ComputerFanSound sound = new ComputerFanSound(ModSounds.COMPUTER_FAN.get(), pos);
                ACTIVE.put(pos, sound);
                minecraft.getSoundManager().play(sound);
            }
        }
    }

    private static boolean inRange(Minecraft minecraft, BlockPos pos) {
        return minecraft.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                <= HEARING_RANGE * HEARING_RANGE;
    }

    private static void stopAll() {
        for (ComputerFanSound sound : ACTIVE.values()) {
            sound.stopLoop();
        }
        ACTIVE.clear();
    }
}
