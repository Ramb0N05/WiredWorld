package com.wiredworld.docker;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.exception.NotModifiedException;
import com.wiredworld.core.NamingSchema;
import com.github.dockerjava.api.command.CreateContainerCmd;
import com.github.dockerjava.api.command.CreateNetworkCmd;
import com.github.dockerjava.api.command.CreateVolumeCmd;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Capability;
import com.github.dockerjava.api.model.Container;
import com.github.dockerjava.api.model.ContainerNetwork;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.Network;
import com.github.dockerjava.api.model.Volume;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.okhttp.OkDockerHttpClient;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * docker-java based engine adapter (REQ-DOC-01). Endpoint is configurable and
 * supports unix sockets, TCP endpoints and Windows named pipes (REQ-DOC-02).
 */
public final class DockerJavaEngineAdapter implements DockerEngineAdapter {

    private final String endpoint;
    private volatile DockerClient client;

    public DockerJavaEngineAdapter(String endpoint) {
        this.endpoint = endpoint;
    }

    private synchronized DockerClient client() {
        if (client == null) {
            try {
                DefaultDockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                        .withDockerHost(endpoint)
                        .build();
                OkDockerHttpClient httpClient = new OkDockerHttpClient.Builder()
                        .dockerHost(config.getDockerHost())
                        .sslConfig(config.getSSLConfig())
                        .connectTimeout(5)
                        .readTimeout(120)
                        .build();
                client = DockerClientImpl.getInstance(config, httpClient);
            } catch (Throwable t) {
                // Missing runtime deps (NoClassDefFoundError) or a broken endpoint must
                // never crash the server thread; surface a controlled error instead.
                throw new IllegalStateException("Docker client unavailable (" + endpoint + "): " + t, t);
            }
        }
        return client;
    }

    @Override
    public boolean isAvailable() {
        try {
            client().pingCmd().exec();
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void createNetwork(String name, String subnet, String gateway, boolean internalNetwork,
                              Map<String, String> labels) {
        CreateNetworkCmd cmd = client().createNetworkCmd()
                .withName(name)
                .withDriver("bridge")
                .withInternal(internalNetwork)
                .withLabels(labels)
                .withIpam(new Network.Ipam()
                        .withConfig(new Network.Ipam.Config()
                                .withSubnet(subnet).withGateway(gateway)));
        cmd.exec();
    }

    @Override
    public void removeNetwork(String name) {
        client().removeNetworkCmd(name).exec();
    }

    @Override
    public void createVolume(String name, Map<String, String> labels) {
        CreateVolumeCmd cmd = client().createVolumeCmd().withName(name).withLabels(labels);
        cmd.exec();
    }

    @Override
    public void removeVolume(String name) {
        client().removeVolumeCmd(name).exec();
    }

    @Override
    public String createContainer(String name, String image, Map<String, String> labels,
                                  List<String> networkNames, Map<String, EndpointConfig> endpointsByNetwork,
                                  List<String> volumeMounts, boolean privileged, List<String> capAdd,
                                  Long memoryBytes, Long pidsLimit, Long cpuLimit, Long shmBytes) {
        HostConfig hostConfig = HostConfig.newHostConfig()
                .withPrivileged(privileged)
                .withCapAdd(capAdd.stream().map(Capability::valueOf).toArray(Capability[]::new));
        if (memoryBytes != null && memoryBytes > 0) {
            hostConfig.withMemory(memoryBytes);
        }
        if (pidsLimit != null && pidsLimit > 0) {
            hostConfig.withPidsLimit(pidsLimit);
        }
        if (cpuLimit != null && cpuLimit > 0) {
            hostConfig.withCpuCount(cpuLimit);
        }
        if (shmBytes != null && shmBytes > 0) {
            hostConfig.withShmSize(shmBytes * 1024L * 1024L);
        }
        List<Bind> binds = new ArrayList<>();
        for (String mount : volumeMounts) {
            String[] parts = mount.split(":", 2);
            binds.add(new Bind(parts[0], new Volume(parts[1])));
        }
        hostConfig.withBinds(binds);

        CreateContainerCmd cmd = client().createContainerCmd(image)
                .withName(name)
                .withLabels(labels)
                .withHostConfig(hostConfig)
                .withNetworkDisabled(true);
        String id = cmd.exec().getId();
        for (String networkName : networkNames) {
            EndpointConfig endpoint = endpointsByNetwork.get(networkName);
            ContainerNetwork containerNetwork = new ContainerNetwork().withNetworkID(networkName);
            if (endpoint != null) {
                containerNetwork.withIpv4Address(endpoint.ip());
                containerNetwork.withMacAddress(endpoint.mac());
            }
            client().connectToNetworkCmd().withNetworkId(networkName).withContainerId(id)
                    .withContainerNetwork(containerNetwork).exec();
        }
        return id;
    }

    @Override
    public void startContainer(String containerIdOrName) {
        try {
            client().startContainerCmd(containerIdOrName).exec();
        } catch (NotModifiedException alreadyRunning) {
            // Docker answers 304 when the container is already running: idempotent success.
        }
    }

    @Override
    public void stopContainer(String containerIdOrName) {
        try {
            client().stopContainerCmd(containerIdOrName).exec();
        } catch (NotModifiedException alreadyStopped) {
            // already stopped: fine
        } catch (RuntimeException e) {
            // stop may time out (docker-java wraps it in UncheckedIOException); escalate
            // to a forceful kill so shutdown/adoption never hangs on a stuck container.
            try {
                client().killContainerCmd(containerIdOrName).exec();
            } catch (RuntimeException killFailed) {
                throw new IllegalStateException(
                        "stop and kill both failed for " + containerIdOrName + ": " + e, e);
            }
        }
    }

    @Override
    public void removeContainer(String containerIdOrName) {
        client().removeContainerCmd(containerIdOrName).withForce(true).exec();
    }

    @Override
    public void connectContainerToNetwork(String containerIdOrName, String networkName, EndpointConfig endpoint) {
        ContainerNetwork containerNetwork = new ContainerNetwork().withNetworkID(networkName);
        if (endpoint != null) {
            containerNetwork.withIpv4Address(endpoint.ip());
            containerNetwork.withMacAddress(endpoint.mac());
        }
        client().connectToNetworkCmd().withNetworkId(networkName).withContainerId(containerIdOrName)
                .withContainerNetwork(containerNetwork).exec();
    }

    @Override
    public void disconnectContainerFromNetwork(String containerIdOrName, String networkName) {
        client().disconnectFromNetworkCmd().withNetworkId(networkName).withContainerId(containerIdOrName).exec();
    }

    @Override
    public List<ContainerInfo> listManagedContainers() {
        List<ContainerInfo> result = new ArrayList<>();
        for (Container c : client().listContainersCmd().withShowAll(true).exec()) {
            Map<String, String> labels = c.getLabels() == null ? Map.of() : c.getLabels();
            if (!"true".equals(labels.get(NamingSchema.MANAGED_LABEL))) {
                continue;
            }
            var inspected = client().inspectContainerCmd(c.getId()).exec();
            List<String> networks = new ArrayList<>();
            if (inspected.getNetworkSettings() != null && inspected.getNetworkSettings().getNetworks() != null) {
                networks.addAll(inspected.getNetworkSettings().getNetworks().keySet());
            }
            result.add(new ContainerInfo(c.getId(), c.getNames()[0].replace("/", ""),
                    c.getImage(), "running".equals(c.getState()), labels, networks));
        }
        return result;
    }

    @Override
    public List<NetworkInfo> listManagedNetworks() {
        List<NetworkInfo> result = new ArrayList<>();
        for (Network n : client().listNetworksCmd().exec()) {
            Map<String, String> labels = n.getLabels() == null ? Map.of() : n.getLabels();
            if (!"true".equals(labels.get(NamingSchema.MANAGED_LABEL))) {
                continue;
            }
            var inspected = client().inspectNetworkCmd().withNetworkId(n.getId()).exec();
            String subnet = "";
            String gateway = "";
            boolean internal = Boolean.TRUE.equals(inspected.getInternal());
            if (inspected.getIpam() != null && !inspected.getIpam().getConfig().isEmpty()) {
                subnet = inspected.getIpam().getConfig().get(0).getSubnet();
                gateway = inspected.getIpam().getConfig().get(0).getGateway();
            }
            result.add(new NetworkInfo(n.getId(), n.getName(), subnet, gateway, internal, labels));
        }
        return result;
    }

    @Override
    public InputStream exportVolumeArchive(String volumeName) {
        String helper = createContainer("wiredworld-export-" + volumeName, "alpine:latest", Map.of(),
                List.of(), Map.of(), List.of(volumeName + ":/data"), false, List.of(), null, null, null, null);
        try {
            startContainer(helper);
            java.nio.file.Path tmp = java.nio.file.Files.createTempFile("wiredworld-export", ".tar");
            try (InputStream in = client().copyArchiveFromContainerCmd(helper, "/data").exec()) {
                in.transferTo(java.nio.file.Files.newOutputStream(tmp));
            }
            return java.nio.file.Files.newInputStream(tmp);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Volume export failed: " + volumeName, e);
        } finally {
            try {
                stopContainer(helper);
                removeContainer(helper);
            } catch (RuntimeException ignored) {
            }
        }
    }

    @Override
    public void importVolumeArchive(String volumeName, InputStream tarStream) {
        String helper = createContainer("wiredworld-import-" + volumeName, "alpine:latest", Map.of(),
                List.of(), Map.of(), List.of(volumeName + ":/data"), false, List.of(), null, null, null, null);
        try {
            startContainer(helper);
            client().copyArchiveToContainerCmd(helper).withRemotePath("/data").withTarInputStream(tarStream).exec();
        } finally {
            try {
                stopContainer(helper);
                removeContainer(helper);
            } catch (RuntimeException ignored) {
            }
        }
    }

    @Override
    public Map<String, EndpointConfig> networkEndpoints(String networkName) {
        Map<String, EndpointConfig> result = new LinkedHashMap<>();
        var network = client().inspectNetworkCmd().withNetworkId(networkName).exec();
        if (network.getContainers() == null) {
            return result;
        }
        for (var entry : network.getContainers().entrySet()) {
            var ep = entry.getValue();
            result.put(entry.getKey(), new EndpointConfig(ep.getIpv4Address(), 0, ep.getMacAddress()));
        }
        return result;
    }
}
