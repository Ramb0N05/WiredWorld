package com.wiredworld.docker.it;

import com.wiredworld.core.NamingSchema;
import com.wiredworld.docker.DockerJavaEngineAdapter;
import com.wiredworld.docker.DockerEngineAdapter.ContainerInfo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** REQ-DOC-04: container lifecycle against the real engine (create, start, stop, remove). */
class ContainerLifecycleIntegrationTest {

    private DockerJavaEngineAdapter adapter;
    private static final String NAME = "wiredworld-it-lifecycle";

    @BeforeEach
    void setUp() {
        adapter = new DockerJavaEngineAdapter("unix:///var/run/docker.sock");
        assumeTrue(adapter.isAvailable(), "docker daemon required");
        adapter.removeContainerQuietly(NAME);
    }

    @AfterEach
    void tearDown() {
        adapter.removeContainerQuietly(NAME);
    }

    @Test
    void lifecycle() {
        String id = adapter.createContainer(NAME, "alpine:latest",
                Map.of(NamingSchema.MANAGED_LABEL, "true"), List.of(), Map.of(),
                List.of(), false, List.of("SYS_ADMIN"), null, null, null, null);
        adapter.startContainer(id);
        try {
            adapter.stopContainer(id);
        } catch (com.github.dockerjava.api.exception.NotModifiedException alreadyStopped) {
            // container exited on its own, stop is a no-op then
        }
        adapter.removeContainer(id);
        List<ContainerInfo> managed = adapter.listManagedContainers();
        assertFalse(managed.stream().anyMatch(c -> c.name().equals(NAME)), "container must be gone");
    }
}
