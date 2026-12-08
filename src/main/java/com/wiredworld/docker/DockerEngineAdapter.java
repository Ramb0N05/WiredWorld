package com.wiredworld.docker;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * Engine-API abstraction of the mod (REQ-ARCH-04, REQ-TST-03). All calls are
 * executed asynchronously by the implementation; the server thread never blocks.
 * The mock implementation backs CI and GameTests without a daemon.
 */
public interface DockerEngineAdapter {

    record ContainerInfo(String id, String name, String image, boolean running,
                         Map<String, String> labels, List<String> networks) {
    }

    record NetworkInfo(String id, String name, String subnet, String gateway,
                       boolean internalNetwork, Map<String, String> labels) {
    }

    record EndpointConfig(String ip, int port, String mac) {
    }

    boolean isAvailable();

    void createNetwork(String name, String subnet, String gateway, boolean internalNetwork,
                       Map<String, String> labels);

    void removeNetwork(String name);

    default void removeNetworkQuietly(String name) {
        try {
            removeNetwork(name);
        } catch (RuntimeException ignored) {
        }
    }

    void createVolume(String name, Map<String, String> labels);

    void removeVolume(String name);

    String createContainer(String name, String image, Map<String, String> labels,
                           List<String> networkNames, Map<String, EndpointConfig> endpointsByNetwork,
                           List<String> volumeMounts, boolean privileged, List<String> capAdd,
                           Long memoryBytes, Long pidsLimit, Long cpuLimit, Long shmBytes);

    void startContainer(String containerIdOrName);

    void stopContainer(String containerIdOrName);

    void removeContainer(String containerIdOrName);

    default void removeContainerQuietly(String containerIdOrName) {
        try {
            removeContainer(containerIdOrName);
        } catch (RuntimeException ignored) {
        }
    }

    void connectContainerToNetwork(String containerIdOrName, String networkName, EndpointConfig endpoint);

    void disconnectContainerFromNetwork(String containerIdOrName, String networkName);

    List<ContainerInfo> listManagedContainers();

    List<NetworkInfo> listManagedNetworks();

    InputStream exportVolumeArchive(String volumeName);

    void importVolumeArchive(String volumeName, InputStream tarStream);

    Map<String, EndpointConfig> networkEndpoints(String networkName);
}
