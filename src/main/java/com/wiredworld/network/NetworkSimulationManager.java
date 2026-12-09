package com.wiredworld.network;

import com.wiredworld.ModErrorReporter;
import com.wiredworld.ModSounds;
import com.wiredworld.blocks.DeviceBlock;
import com.wiredworld.config.WiredWorldConfig;
import com.wiredworld.core.AddressModel;
import com.wiredworld.core.CableGraph;
import com.wiredworld.core.DeviceRole;
import com.wiredworld.core.IslandResolver;
import com.wiredworld.core.NamingSchema;
import com.wiredworld.core.RouterModemProfile;
import com.wiredworld.docker.DockerEngineAdapter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Central simulation unit, exactly one instance per logical server, run after
 * every server tick (REQ-ARCH-01). All docker engine calls are dispatched to
 * the async adapter; results are consumed from a thread-safe queue in the next
 * tick (REQ-ARCH-04). Recomputation happens only for networks marked dirty
 * (REQ-ARCH-06).
 */
public final class NetworkSimulationManager {

    private static NetworkSimulationManager instance;

    private final MinecraftServer server;
    private final DockerEngineAdapter adapter;
    private final CableGraph graph = new CableGraph();
    private final Map<Long, RegisteredDevice> devices = new LinkedHashMap<>();
    private final Map<Long, Long> placementTimes = new HashMap<>();
    private final Set<Integer> dirtyNetworks = ConcurrentHashMap.newKeySet();
    private final ConcurrentLinkedQueue<Runnable> mainThreadResults = new ConcurrentLinkedQueue<>();
    private long tickCounter;

    public record RegisteredDevice(long pos, int networkId, int deviceId, UUID identity,
                                   DeviceRole role, boolean powered) {
    }

    private NetworkSimulationManager(MinecraftServer server, DockerEngineAdapter adapter) {
        this.server = server;
        this.adapter = adapter;
    }

    public static synchronized NetworkSimulationManager get(MinecraftServer server, DockerEngineAdapter adapter) {
        if (instance == null) {
            instance = new NetworkSimulationManager(server, adapter);
        }
        return instance;
    }

    public static synchronized void resetForTests() {
        instance = null;
    }

    public CableGraph graph() {
        return graph;
    }

    public void registerDevice(long pos, int networkId, int deviceId, UUID identity,
                               DeviceRole role, boolean powered) {
        devices.put(pos, new RegisteredDevice(pos, networkId, deviceId, identity, role, powered));
        placementTimes.putIfAbsent(pos, System.currentTimeMillis());
        graph.addDeviceNode(pos);
        markDirty(networkId);
        com.wiredworld.ModLog.debug("device registered at " + BlockPos.of(pos) + " role=" + role);
    }

    public void unregisterDevice(long pos) {
        RegisteredDevice removed = devices.remove(pos);
        if (removed != null) {
            graph.removeNode(pos);
            markDirty(removed.networkId());
            com.wiredworld.ModLog.debug("device unregistered at " + BlockPos.of(pos));
        }
    }

    public void markDirty(int networkId) {
        dirtyNetworks.add(networkId);
    }

    public boolean isDirty(int networkId) {
        return dirtyNetworks.contains(networkId);
    }

    public Map<Long, RegisteredDevice> devices() {
        return devices;
    }

    public void onServerTick() {
        try {
            Runnable r;
            while ((r = mainThreadResults.poll()) != null) {
                r.run();
            }
            tickCounter++;
            if (dirtyNetworks.isEmpty()) {
                return; // REQ-ARCH-06: no topology change, no work this tick
            }
            List<Integer> dirty = new ArrayList<>(dirtyNetworks);
            dirtyNetworks.clear();
            AddressModel addresses = AddressModel.parse(WiredWorldConfig.common.supernet.get());
            Map<Integer, Map<Long, Integer>> byNetwork = new HashMap<>();
            for (RegisteredDevice device : devices.values()) {
                byNetwork.computeIfAbsent(device.networkId(), k -> new LinkedHashMap<>())
                        .put(device.pos(), device.deviceId());
            }
            List<IslandResolver.NetworkResolution> resolutions =
                    IslandResolver.resolve(graph, byNetwork, placementTimes);
            for (IslandResolver.NetworkResolution resolution : resolutions) {
                try {
                    applyResolution(addresses, resolution);
                } catch (Throwable t) {
                    markDevicesError(resolution);
                    ModErrorReporter.report(server, "network resolution (network " + resolution.networkId() + ")", t);
                }
            }
            updateComputerPowerStates(resolutions);
        } catch (Throwable t) {
            ModErrorReporter.report(server, "network simulation tick", t);
        }
    }

    /** Best effort: flag the devices of the failed network as errored. */
    private void markDevicesError(IslandResolver.NetworkResolution resolution) {
        try {
            for (long pos : resolution.activeIsland()) {
                RegisteredDevice device = devices.get(pos);
                if (device == null) {
                    continue;
                }
                BlockPos blockPos = BlockPos.of(pos);
                var level = server.overworld();
                var state = level.getBlockState(blockPos);
                if (state.hasProperty(DeviceBlock.ERROR) && !state.getValue(DeviceBlock.ERROR)) {
                    level.setBlock(blockPos, state.setValue(DeviceBlock.ERROR, true), 3);
                }
            }
        } catch (Throwable t) {
            ModErrorReporter.report(server, "error state update", t);
        }
    }

    /**
     * Power state of computers (REQ-SND-04/05): a computer is powered while it
     * belongs to an active, conflict-free island. On the transition into
     * powered the power-on beep sounds exactly once at the block; the seamless
     * fan loop itself is rendered client-side per powered computer.
     */
    private void updateComputerPowerStates(List<IslandResolver.NetworkResolution> resolutions) {
        for (RegisteredDevice device : devices.values()) {
            if (device.role() != DeviceRole.COMPUTER) {
                continue; // computers only, not router/switch/modem/monitor/browser
            }
            boolean powered = resolutions.stream().anyMatch(r ->
                    r.activeIsland().contains(device.pos()) && !r.conflicts().containsKey(device.pos()));
            setPowered(BlockPos.of(device.pos()), powered);
        }
    }

    private void setPowered(BlockPos pos, boolean powered) {
        try {
            var level = server.overworld();
            var state = level.getBlockState(pos);
            if (!state.hasProperty(DeviceBlock.POWERED) || state.getValue(DeviceBlock.POWERED) == powered) {
                return;
            }
            level.setBlock(pos, state.setValue(DeviceBlock.POWERED, powered), 3);
            if (powered) {
                level.playSound(null, pos, ModSounds.POWER_ON_BEEP.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        } catch (Throwable t) {
            ModErrorReporter.report(server, "power state update", t);
        }
    }

    private void applyResolution(AddressModel addresses, IslandResolver.NetworkResolution resolution) {
        int networkId = resolution.networkId();
        String networkName = NamingSchema.networkName(networkId);
        boolean anyActive = devices.values().stream()
                .anyMatch(d -> d.networkId() == networkId && resolution.activeIsland().contains(d.pos()));
        if (anyActive && !adapter.isAvailable()) {
            return; // REQ-DOC-13: error state, world stays playable
        }
        if (anyActive && adapter.listManagedNetworks().stream().noneMatch(n -> n.name().equals(networkName))) {
            adapter.createNetwork(networkName, addresses.subnetCidr(networkId), addresses.gatewayAddress(networkId),
                    true, Map.of(NamingSchema.MANAGED_LABEL, "true",
                            NamingSchema.NETWORK_LABEL, Integer.toString(networkId))); // REQ-NET-05
        }
        for (long pos : resolution.activeIsland()) {
            RegisteredDevice device = devices.get(pos);
            if (device == null || resolution.conflicts().containsKey(pos)) {
                continue; // REQ-NET-12: conflicted device stays offline
            }
            String containerName = NamingSchema.containerName(device.identity());
            String ip = addresses.deviceAddress(networkId, device.deviceId());
            boolean exists = adapter.listManagedContainers().stream().anyMatch(c -> c.name().equals(containerName));
            if (!exists) {
                adapter.createContainer(containerName, imageFor(device.role()),
                        NamingSchema.managedLabels(device.role(), device.identity(), networkId),
                        List.of(networkName),
                        Map.of(networkName, new DockerEngineAdapter.EndpointConfig(ip, 0, null)),
                        List.of(), false, List.of(), null, null, null, null);
            }
            adapter.startContainer(containerName);
        }
    }

    private String imageFor(DeviceRole role) {
        return switch (role) {
            case COMPUTER -> WiredWorldConfig.common.computerDefaultImage.get();
            case BROWSER, ADMIN_BROWSER -> WiredWorldConfig.common.browserImage.get();
            case ROUTER -> RouterModemProfile.ROUTER_FRR.image();
            case MODEM -> RouterModemProfile.MODEM_NAT.image();
        };
    }

    /** Stops all managed containers on controlled server stop (REQ-DOC-04 row 10, REQ-DOC-14). */
    public void onServerStopping() {
        try {
            if (!WiredWorldConfig.common.stopContainersOnServerStop.get()) {
                return;
            }
            if (adapter.isAvailable()) {
                for (DockerEngineAdapter.ContainerInfo info : adapter.listManagedContainers()) {
                    if (info.running()) {
                        try {
                            adapter.stopContainer(info.id());
                        } catch (Throwable t) {
                            ModErrorReporter.report(server, "stop container " + info.name(), t);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            ModErrorReporter.report(server, "server stop container cleanup", t);
        }
    }
}
