package com.wiredworld.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Resolves, per network ID, which island is active (REQ-NET-07, REQ-NET-08,
 * REQ-NET-12). The island containing the anchor device is active; devices of
 * other islands of the same network ID stay offline. Duplicate device IDs
 * inside the active island put the later-configured device into conflict.
 */
public final class IslandResolver {

    public record NetworkResolution(
            int networkId,
            Set<Long> activeIsland,
            long anchor,
            List<Long> offlineDevices,
            Map<Long, Long> conflicts) {
    }

    private IslandResolver() {
    }

    public static List<NetworkResolution> resolve(CableGraph graph,
                                                  Map<Integer, Map<Long, Integer>> devicesByNetwork,
                                                  Map<Long, Long> placementTimes) {
        List<NetworkResolution> results = new ArrayList<>();
        for (Map.Entry<Integer, Map<Long, Integer>> entry : devicesByNetwork.entrySet()) {
            int networkId = entry.getKey();
            Map<Long, Integer> devices = entry.getValue();
            List<Set<Long>> islands = graph.islandsOf(devices.keySet());
            long anchor = AnchorSelector.selectAnchor(devices.keySet(), placementTimes);
            Set<Long> activeIsland = null;
            for (Set<Long> island : islands) {
                if (island.contains(anchor)) {
                    activeIsland = island;
                    break;
                }
            }
            if (activeIsland == null) {
                activeIsland = Set.of(anchor);
            }
            List<Long> offline = new ArrayList<>();
            for (long pos : devices.keySet()) {
                if (!activeIsland.contains(pos)) {
                    offline.add(pos);
                }
            }
            Map<Long, Long> conflicts = new LinkedHashMap<>();
            Map<Integer, List<Long>> byDeviceId = new HashMap<>();
            for (long pos : activeIsland) {
                byDeviceId.computeIfAbsent(devices.get(pos), k -> new ArrayList<>()).add(pos);
            }
            for (List<Long> group : byDeviceId.values()) {
                if (group.size() > 1) {
                    group.sort((a, b) -> {
                        int byTime = Long.compare(placementTimes.getOrDefault(a, 0L),
                                placementTimes.getOrDefault(b, 0L));
                        return byTime != 0 ? byTime : Long.compare(a, b);
                    });
                    for (int i = 1; i < group.size(); i++) {
                        conflicts.put(group.get(i), group.get(0));
                    }
                }
            }
            results.add(new NetworkResolution(networkId, activeIsland, anchor, offline, conflicts));
        }
        return results;
    }
}
