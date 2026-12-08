package com.wiredworld;

import com.wiredworld.core.PoeHopCounter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-ENR-09: hop counting from last dedicated supply; extractor chain continues the counter. */
class PoeHopCounterTest {

    @Test
    void dedicatedSupplyResetsToZero() {
        assertEquals(0, PoeHopCounter.dedicatedHops());
    }

    @Test
    void forwardingIncrements() {
        assertEquals(1, PoeHopCounter.forwardedHops(0));
        assertEquals(3, PoeHopCounter.forwardedHops(2));
    }

    @Test
    void maxHopsOneChain() {
        assertTrue(PoeHopCounter.canForward(0, 1));
        assertFalse(PoeHopCounter.canForward(1, 1));
    }

    @Test
    void extractorChainContinuesCounter() {
        assertEquals(2, PoeHopCounter.extractorChainHops(1, 5));
        assertEquals(-1, PoeHopCounter.extractorChainHops(1, 1));
        assertEquals(-1, PoeHopCounter.extractorChainHops(0, 0));
    }

    @Test
    void negativeIsUnlimited() {
        assertTrue(PoeHopCounter.canForward(1000, -1));
    }
}
