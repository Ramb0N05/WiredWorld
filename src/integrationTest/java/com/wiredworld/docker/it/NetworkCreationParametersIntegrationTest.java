package com.wiredworld.docker.it;

import com.wiredworld.core.NamingSchema;
import com.wiredworld.docker.DockerEngineAdapter.NetworkInfo;
import com.wiredworld.docker.DockerJavaEngineAdapter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** REQ-NET-05: bridge network with subnet, gateway .254, internal flag and labels. */
class NetworkCreationParametersIntegrationTest {

    private DockerJavaEngineAdapter adapter;
    private static final String NET = "wiredworld-it-net05";

    @BeforeEach
    void setUp() {
        adapter = new DockerJavaEngineAdapter("unix:///var/run/docker.sock");
        assumeTrue(adapter.isAvailable(), "docker daemon required");
        adapter.removeNetworkQuietly(NET);
    }

    @AfterEach
    void tearDown() {
        adapter.removeNetworkQuietly(NET);
    }

    @Test
    void networkParameters() {
        adapter.createNetwork(NET, "10.10.99.0/24", "10.10.99.254", true,
                Map.of(NamingSchema.MANAGED_LABEL, "true"));
        NetworkInfo info = adapter.listManagedNetworks().stream()
                .filter(n -> n.name().equals(NET)).findFirst().orElseThrow();
        assertEquals("10.10.99.0/24", info.subnet());
        assertEquals("10.10.99.254", info.gateway());
        assertTrue(info.internalNetwork(), "network must be internal");
        assertEquals("true", info.labels().get(NamingSchema.MANAGED_LABEL));
    }
}
