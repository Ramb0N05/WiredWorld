package com.wiredworld.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Block entity of all configurable device blocks. Holds every configurable
 * value (REQ-BLK-01): network ID, device ID, NICs, image override, profile,
 * resource limits, identity, volume configuration and static routes.
 */
public class DeviceBlockEntity extends BlockEntity {

    private int networkId;
    private int deviceId = 1;
    private UUID identity;
    private String imageOverride = "";
    private String profile = "";
    private long cpuLimit;
    private long memoryMb;
    private long pidsLimit;
    private final List<String> volumeMounts = new ArrayList<>();
    private final List<String> nics = new ArrayList<>();
    private final List<String> staticRoutes = new ArrayList<>();

    public DeviceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DEVICE.get(), pos, state);
    }

    public int networkId() {
        return networkId;
    }

    public void setNetworkId(int networkId) {
        this.networkId = networkId;
        setChanged();
    }

    public int deviceId() {
        return deviceId;
    }

    public void setDeviceId(int deviceId) {
        this.deviceId = deviceId;
        setChanged();
    }

    public UUID identity() {
        return identity;
    }

    public void setIdentity(UUID identity) {
        this.identity = identity;
        setChanged();
    }

    public String imageOverride() {
        return imageOverride;
    }

    public void setImageOverride(String imageOverride) {
        this.imageOverride = imageOverride;
        setChanged();
    }

    public String profile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
        setChanged();
    }

    public List<String> volumeMounts() {
        return volumeMounts;
    }

    public List<String> nics() {
        return nics;
    }

    public List<String> staticRoutes() {
        return staticRoutes;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("networkId", networkId);
        tag.putInt("deviceId", deviceId);
        if (identity != null) {
            tag.putUUID("identity", identity);
        }
        tag.putString("imageOverride", imageOverride);
        tag.putString("profile", profile);
        tag.putLong("cpuLimit", cpuLimit);
        tag.putLong("memoryMb", memoryMb);
        tag.putLong("pidsLimit", pidsLimit);
        tag.putString("volumes", String.join(";", volumeMounts));
        tag.putString("nics", String.join(";", nics));
        tag.putString("staticRoutes", String.join(";", staticRoutes));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        networkId = tag.getInt("networkId");
        deviceId = tag.getInt("deviceId");
        identity = tag.hasUUID("identity") ? tag.getUUID("identity") : null;
        imageOverride = tag.getString("imageOverride");
        profile = tag.getString("profile");
        cpuLimit = tag.getLong("cpuLimit");
        memoryMb = tag.getLong("memoryMb");
        pidsLimit = tag.getLong("pidsLimit");
        volumeMounts.clear();
        for (String s : tag.getString("volumes").split(";")) {
            if (!s.isEmpty()) {
                volumeMounts.add(s);
            }
        }
        nics.clear();
        for (String s : tag.getString("nics").split(";")) {
            if (!s.isEmpty()) {
                nics.add(s);
            }
        }
        staticRoutes.clear();
        for (String s : tag.getString("staticRoutes").split(";")) {
            if (!s.isEmpty()) {
                staticRoutes.add(s);
            }
        }
    }
}
