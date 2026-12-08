package com.wiredworld.core;

/**
 * PoE hop accounting (REQ-ENR-09, REQ-ENR-10, REQ-ENR-14).
 * Hops are counted from the last dedicated supply: a dedicated supply resets the
 * counter to 0, every forwarding into another cable network increments it, and a
 * block only forwards while the received counter is below poeMaxHops.
 * Negative poeMaxHops means unlimited forwarding; 0 disables forwarding at
 * PoE-supplied PoE switches entirely.
 */
public final class PoeHopCounter {

    public static final int UNLIMITED = -1;

    private PoeHopCounter() {
    }

    public static boolean canForward(int receivedHops, int poeMaxHops) {
        if (poeMaxHops < 0) {
            return true;
        }
        return receivedHops < poeMaxHops;
    }

    public static int forwardedHops(int receivedHops) {
        return receivedHops + 1;
    }

    public static int dedicatedHops() {
        return 0;
    }

    /**
     * Hop count injected by a PoE injector whose input chain traces back to a PoE extractor
     * of a source network (REQ-ENR-14): continues the source counter, -1 when blocked.
     */
    public static int extractorChainHops(int sourceNetworkHops, int poeMaxHops) {
        if (poeMaxHops >= 0 && sourceNetworkHops >= poeMaxHops) {
            return -1;
        }
        return sourceNetworkHops + 1;
    }
}
