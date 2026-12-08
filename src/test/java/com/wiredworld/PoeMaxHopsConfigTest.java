package com.wiredworld;

import com.wiredworld.core.PoeHopCounter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-ENR-10: poeMaxHops 0 disables forwarding, 1 allows one hop, -1 unlimited. */
class PoeMaxHopsConfigTest {

    @Test
    void zeroDisablesForwarding() {
        assertFalse(PoeHopCounter.canForward(0, 0));
    }

    @Test
    void oneAllowsSingleHop() {
        assertTrue(PoeHopCounter.canForward(0, 1));
        assertFalse(PoeHopCounter.canForward(1, 1));
    }

    @Test
    void negativeUnlimited() {
        assertTrue(PoeHopCounter.canForward(999, -1));
    }
}
