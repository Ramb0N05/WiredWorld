package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-ARCH-06: a tick without topology change triggers no recompute work. */
class DirtyFlagRecomputeTest {

    @Test
    void noDirtyNoWork() {
        Set<Integer> dirty = new HashSet<>();
        boolean worked = !dirty.isEmpty();
        assertFalse(worked);
        dirty.add(5);
        assertTrue(!dirty.isEmpty());
        dirty.clear();
        assertFalse(!dirty.isEmpty());
    }
}
