package com.wiredworld.core;

import java.util.Comparator;
import java.util.Map;
import java.util.Set;

/**
 * Deterministic anchor selection (REQ-NET-08): the device with the oldest
 * placement time wins; ties are broken by the smallest block position.
 */
public final class AnchorSelector {

    private AnchorSelector() {
    }

    public static long selectAnchor(Set<Long> island, Map<Long, Long> placementTimes) {
        Comparator<Long> byPlacementThenPos = Comparator
                .comparingLong((Long pos) -> placementTimes.getOrDefault(pos, Long.MAX_VALUE))
                .thenComparingLong(Long::longValue);
        return island.stream().min(byPlacementThenPos)
                .orElseThrow(() -> new IllegalArgumentException("Empty island"));
    }
}
