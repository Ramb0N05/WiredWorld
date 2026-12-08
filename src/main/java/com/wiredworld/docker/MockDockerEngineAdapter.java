package com.wiredworld.docker;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * In-memory adapter used by CI, GameTests and unit tests without a daemon
 * (REQ-TST-02, REQ-TST-04). Implements the full lifecycle table of REQ-DOC-04.
 */
public class MockDockerEngineAdapter implements DockerEngineAdapter {

    private final Map<String, NetworkInfo> networks = new LinkedHashMap<>();
    private final Map<String, ContainerInfo> containers = new LinkedHashMap<>();
    private final Map<String, Map<String, String>> volumes = new LinkedHashMap<>();
    private final Map<String, Map<String, EndpointConfig>> endpoints = new LinkedHashMap<>();
    private boolean available = true;

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    @Override
    public void createNetwork(String name, String subnet, String gateway, boolean internalNetwork,
                              Map<String, String> labels) {
        checkAvailable();
        networks.put(name, new NetworkInfo(UUID.randomUUID().toString(), name, subnet, gateway,
                internalNetwork, labels));
    }

    @Override
    public void removeNetwork(String name) {
        checkAvailable();
        networks.remove(name);
    }

    @Override
    public void createVolume(String name, Map<String, String> labels) {
        checkAvailable();
        volumes.put(name, labels);
    }

    @Override
    public void removeVolume(String name) {
        checkAvailable();
        volumes.remove(name);
    }

    @Override
    public String createContainer(String name, String image, Map<String, String> labels,
                                  List<String> networkNames, Map<String, EndpointConfig> endpointsByNetwork,
                                  List<String> volumeMounts, boolean privileged, List<String> capAdd,
                                  Long memoryBytes, Long pidsLimit, Long cpuLimit, Long shmBytes) {
        checkAvailable();
        String id = UUID.randomUUID().toString();
        containers.put(id, new ContainerInfo(id, name, image, false, labels, new ArrayList<>(networkNames)));
        endpoints.put(id, new LinkedHashMap<>(endpointsByNetwork));
        return id;
    }

    @Override
    public void startContainer(String containerIdOrName) {
        checkAvailable();
        ContainerInfo info = find(containerIdOrName);
        containers.put(info.id(), withRunning(info, true));
    }

    @Override
    public void stopContainer(String containerIdOrName) {
        checkAvailable();
        ContainerInfo info = find(containerIdOrName);
        containers.put(info.id(), withRunning(info, false));
    }

    @Override
    public void removeContainer(String containerIdOrName) {
        checkAvailable();
        ContainerInfo info = find(containerIdOrName);
        containers.remove(info.id());
        endpoints.remove(info.id());
    }

    @Override
    public void connectContainerToNetwork(String containerIdOrName, String networkName, EndpointConfig endpoint) {
        checkAvailable();
        ContainerInfo info = find(containerIdOrName);
        List<String> nets = new ArrayList<>(info.networks());
        if (!nets.contains(networkName)) {
            nets.add(networkName);
        }
        containers.put(info.id(), new ContainerInfo(info.id(), info.name(), info.image(), info.running(),
                info.labels(), nets));
        endpoints.computeIfAbsent(info.id(), k -> new LinkedHashMap<>()).put(networkName, endpoint);
    }

    @Override
    public void disconnectContainerFromNetwork(String containerIdOrName, String networkName) {
        checkAvailable();
        ContainerInfo info = find(containerIdOrName);
        List<String> nets = new ArrayList<>(info.networks());
        nets.remove(networkName);
        containers.put(info.id(), new ContainerInfo(info.id(), info.name(), info.image(), info.running(),
                info.labels(), nets));
        Map<String, EndpointConfig> eps = endpoints.get(info.id());
        if (eps != null) {
            eps.remove(networkName);
        }
    }

    @Override
    public List<ContainerInfo> listManagedContainers() {
        return new ArrayList<>(containers.values());
    }

    @Override
    public List<NetworkInfo> listManagedNetworks() {
        return new ArrayList<>(networks.values());
    }

    @Override
    public InputStream exportVolumeArchive(String volumeName) {
        checkAvailable();
        if (!volumes.containsKey(volumeName)) {
            throw new IllegalStateException("Unknown volume: " + volumeName);
        }
        return new ByteArrayInputStream(new byte[0]);
    }

    @Override
    public void importVolumeArchive(String volumeName, InputStream tarStream) {
        checkAvailable();
        if (!volumes.containsKey(volumeName)) {
            throw new IllegalStateException("Unknown volume: " + volumeName);
        }
    }

    @Override
    public Map<String, EndpointConfig> networkEndpoints(String networkName) {
        Map<String, EndpointConfig> result = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, EndpointConfig>> e : endpoints.entrySet()) {
            EndpointConfig ep = e.getValue().get(networkName);
            if (ep != null) {
                ContainerInfo info = containers.get(e.getKey());
                result.put(info != null ? info.name() : e.getKey(), ep);
            }
        }
        return result;
    }

    public boolean hasNetwork(String name) {
        return networks.containsKey(name);
    }

    public boolean hasContainer(String name) {
        return containers.values().stream().anyMatch(c -> c.name().equals(name));
    }

    public boolean hasVolume(String name) {
        return volumes.containsKey(name);
    }

    public ContainerInfo containerByName(String name) {
        return containers.values().stream().filter(c -> c.name().equals(name)).findFirst().orElse(null);
    }

    private static ContainerInfo withRunning(ContainerInfo info, boolean running) {
        return new ContainerInfo(info.id(), info.name(), info.image(), running, info.labels(), info.networks());
    }

    private ContainerInfo find(String idOrName) {
        ContainerInfo byId = containers.get(idOrName);
        if (byId != null) {
            return byId;
        }
        return containers.values().stream().filter(c -> c.name().equals(idOrName)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Unknown container: " + idOrName));
    }

    private void checkAvailable() {
        if (!available) {
            throw new IllegalStateException("Docker daemon not reachable");
        }
    }
}
