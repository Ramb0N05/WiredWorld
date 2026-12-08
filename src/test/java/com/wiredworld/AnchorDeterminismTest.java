package com.wiredworld;

import com.wiredworld.core.AnchorSelector;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** REQ-NET-08: anchor is the oldest placement; ties break to the smallest position. */
class AnchorDeterminismTest {

    @Test
    void oldestPlacementWins() {
        Set<Long> island = Set.of(100L, 200L, 300L);
        Map<Long, Long> times = Map.of(100L, 300L, 200L, 100L, 300L, 200L);
        assertEquals(200L, AnchorSelector.selectAnchor(island, times));
    }

    @Test
    void tieBreaksToSmallestPosition() {
        Set<Long> island = Set.of(300L, 100L, 200L);
        Map<Long, Long> times = Map.of(100L, 50L, 200L, 50L, 300L, 50L);
        assertEquals(100L, AnchorSelector.selectAnchor(island, times));
    }
}
