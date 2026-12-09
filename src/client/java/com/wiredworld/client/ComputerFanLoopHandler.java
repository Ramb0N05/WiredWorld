package com.wiredworld.client;

import com.wiredworld.ModSounds;
import com.wiredworld.blocks.DeviceBlock;
import com.wiredworld.core.DeviceRole;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Client-side manager of the seamless computer fan loop (REQ-SND-04): exactly
 * one looping sound instance per loaded, powered computer block (computers
 * only, not router/switch/modem/monitor). Instances start when a computer is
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
        for (BlockEntity blockEntity : level.blockEntities) {
            BlockState state = blockEntity.getBlockState();
            if (state.getBlock() instanceof DeviceBlock device
                    && device.role() == DeviceRole.COMPUTER
                    && state.getValue(DeviceBlock.POWERED)) {
                poweredComputers.add(blockEntity.getBlockPos());
            }
        }
        ACTIVE.entrySet().removeIf(entry -> {
            BlockPos pos = entry.getKey();
            boolean keep = poweredComputers.contains(pos) && inRange(minecraft, pos);
            if (!keep) {
                entry.getValue().stop();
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
            sound.stop();
        }
        ACTIVE.clear();
    }
}
