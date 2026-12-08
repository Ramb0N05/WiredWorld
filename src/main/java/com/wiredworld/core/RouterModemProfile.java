package com.wiredworld.core;

/**
 * Predefined image/capability profiles for routers and modems (REQ-DOC-08).
 * vyos requires the opt-in switch allowPrivilegedProfiles and a manually
 * imported VyOS image; privileged is exclusive to that profile (REQ-DOC-09).
 */
public enum RouterModemProfile {
    ROUTER_FRR("frr", "frrouting/frr", false, false),
    ROUTER_OPENWRT("openwrt", "wiredworld/openwrt:25.12.6", false, false),
    ROUTER_VYOS("vyos", "vyos/vyos", true, true),
    MODEM_NAT("nat", "ghcr.io/lemmi/nftables", false, false),
    MODEM_OPENWRT("openwrt", "wiredworld/openwrt:25.12.6", false, false);

    private final String profileName;
    private final String image;
    private final boolean privileged;
    private final boolean requiresOptIn;

    RouterModemProfile(String profileName, String image, boolean privileged, boolean requiresOptIn) {
        this.profileName = profileName;
        this.image = image;
        this.privileged = privileged;
        this.requiresOptIn = requiresOptIn;
    }

    public String profileName() {
        return profileName;
    }

    public String image() {
        return image;
    }

    public boolean privileged() {
        return privileged;
    }

    public boolean requiresOptIn() {
        return requiresOptIn;
    }

    public static RouterModemProfile forRouter(String name) {
        return switch (name) {
            case "frr" -> ROUTER_FRR;
            case "openwrt" -> ROUTER_OPENWRT;
            case "vyos" -> ROUTER_VYOS;
            default -> throw new IllegalArgumentException("Unknown router profile: " + name);
        };
    }

    public static RouterModemProfile forModem(String name) {
        return switch (name) {
            case "nat" -> MODEM_NAT;
            case "openwrt" -> MODEM_OPENWRT;
            default -> throw new IllegalArgumentException("Unknown modem profile: " + name);
        };
    }
}
