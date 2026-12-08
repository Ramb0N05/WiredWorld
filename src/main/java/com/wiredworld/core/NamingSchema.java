package com.wiredworld.core;

import java.util.Map;
import java.util.UUID;

/** Naming and label schema for all managed docker objects (REQ-DOC-03). */
public final class NamingSchema {

    public static final String MANAGED_LABEL = "wiredworld.managed";
    public static final String ROLE_LABEL = "wiredworld.role";
    public static final String IDENTITY_LABEL = "wiredworld.identity";
    public static final String NETWORK_LABEL = "wiredworld.network";
    public static final String UPLINK_NETWORK_NAME = "wiredworld-uplink";

    private NamingSchema() {
    }

    public static String shortId(UUID uuid) {
        return uuid.toString().replace("-", "").substring(0, 12);
    }

    public static String containerName(UUID identity) {
        return "wiredworld-comp-" + shortId(identity);
    }

    public static String networkName(int networkId) {
        AddressModel.requireValidNetworkId(networkId);
        return String.format("wiredworld-net-%03d", networkId);
    }

    public static String volumeName(UUID volumeId) {
        return "wiredworld-vol-" + volumeId;
    }

    public static String networkAlias(int networkId, int deviceId) {
        AddressModel.requireValidNetworkId(networkId);
        AddressModel.requireValidDeviceId(deviceId);
        return "wiredworld-" + networkId + "-" + deviceId;
    }

    public static Map<String, String> managedLabels(DeviceRole role, UUID identity, int networkId) {
        return Map.of(
                MANAGED_LABEL, "true",
                ROLE_LABEL, role.labelValue(),
                IDENTITY_LABEL, identity.toString(),
                NETWORK_LABEL, Integer.toString(networkId));
    }
}
