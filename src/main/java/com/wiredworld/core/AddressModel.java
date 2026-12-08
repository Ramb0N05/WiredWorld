package com.wiredworld.core;

import java.util.Objects;

/**
 * IPv4 address model for logical networks (REQ-NET-01 to REQ-NET-03).
 * A network ID (0-255) maps to the /24 subnet <supernet-octet-3 = id>.0/24
 * inside a configurable /16 supernet (default 10.10.0.0/16).
 * Device IDs cover 1-253; .0, .254 (docker bridge gateway) and .255 are reserved.
 */
public final class AddressModel {

    public static final int MIN_NETWORK_ID = 0;
    public static final int MAX_NETWORK_ID = 255;
    public static final int MIN_DEVICE_ID = 1;
    public static final int MAX_DEVICE_ID = 253;
    public static final int GATEWAY_DEVICE_ID = 254;
    public static final String DEFAULT_SUPERNET = "10.10.0.0/16";

    private final int supernetA;
    private final int supernetB;

    private AddressModel(int supernetA, int supernetB) {
        this.supernetA = supernetA;
        this.supernetB = supernetB;
    }

    public static AddressModel parse(String supernet) {
        Objects.requireNonNull(supernet, "supernet");
        String[] parts = supernet.split("/");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Supernet must be CIDR notation: " + supernet);
        }
        int prefix;
        try {
            prefix = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid prefix length in supernet: " + supernet);
        }
        if (prefix != 16) {
            throw new IllegalArgumentException("Supernet must be a /16, got /" + prefix + ": " + supernet);
        }
        String[] octets = parts[0].split("\\.");
        if (octets.length != 4) {
            throw new IllegalArgumentException("Supernet must be IPv4: " + supernet);
        }
        int[] values = new int[4];
        for (int i = 0; i < 4; i++) {
            try {
                values[i] = Integer.parseInt(octets[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid octet in supernet: " + supernet);
            }
            if (values[i] < 0 || values[i] > 255) {
                throw new IllegalArgumentException("Octet out of range in supernet: " + supernet);
            }
        }
        return new AddressModel(values[0], values[1]);
    }

    public static AddressModel defaultModel() {
        return parse(DEFAULT_SUPERNET);
    }

    public static boolean isValidNetworkId(int networkId) {
        return networkId >= MIN_NETWORK_ID && networkId <= MAX_NETWORK_ID;
    }

    public static boolean isValidDeviceId(int deviceId) {
        return deviceId >= MIN_DEVICE_ID && deviceId <= MAX_DEVICE_ID;
    }

    public String subnetCidr(int networkId) {
        requireValidNetworkId(networkId);
        return supernetA + "." + supernetB + "." + networkId + ".0/24";
    }

    public String gatewayAddress(int networkId) {
        requireValidNetworkId(networkId);
        return supernetA + "." + supernetB + "." + networkId + "." + GATEWAY_DEVICE_ID;
    }

    public String deviceAddress(int networkId, int deviceId) {
        requireValidNetworkId(networkId);
        requireValidDeviceId(deviceId);
        return supernetA + "." + supernetB + "." + networkId + "." + deviceId;
    }

    public static void requireValidNetworkId(int networkId) {
        if (!isValidNetworkId(networkId)) {
            throw new IllegalArgumentException("Network ID out of range 0-255: " + networkId);
        }
    }

    public static void requireValidDeviceId(int deviceId) {
        if (!isValidDeviceId(deviceId)) {
            throw new IllegalArgumentException(
                    "Device ID out of range 1-253 (0, 254 and 255 are reserved): " + deviceId);
        }
    }
}
