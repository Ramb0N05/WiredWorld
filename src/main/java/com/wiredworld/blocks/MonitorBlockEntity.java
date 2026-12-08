package com.wiredworld.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Monitor settings BE, stored at the block with the smallest position of the
 * rectangle (REQ-MON-05). Settings: mode (terminal, graphic, image-only),
 * internal VNC port, image choice and scaling.
 */
public class MonitorBlockEntity extends BlockEntity {

    public static final String MODE_TERMINAL = "terminal";
    public static final String MODE_GRAPHIC = "graphic";
    public static final String MODE_IMAGE = "image";

    private String mode = MODE_TERMINAL;
    private int vncPort = 5900;
    private String imageName = "";
    private String scaling = "fit";

    public MonitorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MONITOR.get(), pos, state);
    }

    public String mode() {
        return mode;
    }

    public int vncPort() {
        return vncPort;
    }

    public String imageName() {
        return imageName;
    }

    public String scaling() {
        return scaling;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("mode", mode);
        tag.putInt("vncPort", vncPort);
        tag.putString("imageName", imageName);
        tag.putString("scaling", scaling);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mode = tag.getString("mode");
        vncPort = tag.getInt("vncPort");
        imageName = tag.getString("imageName");
        scaling = tag.getString("scaling");
    }
}
