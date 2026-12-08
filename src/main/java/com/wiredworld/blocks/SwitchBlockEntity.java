package com.wiredworld.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Switch block entity, carried by the primary segment only (REQ-BLK-06).
 * The MAC table is derived from docker endpoint information at runtime
 * (REQ-GUI-06).
 */
public class SwitchBlockEntity extends BlockEntity {

    private final Map<String, String> lastMacTable = new LinkedHashMap<>();

    public SwitchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SWITCH.get(), pos, state);
    }

    public Map<String, String> lastMacTable() {
        return lastMacTable;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CompoundTag table = new CompoundTag();
        lastMacTable.forEach(table::putString);
        tag.put("macTable", table);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lastMacTable.clear();
        CompoundTag table = tag.getCompound("macTable");
        for (String key : table.getAllKeys()) {
            lastMacTable.put(key, table.getString(key));
        }
    }
}
