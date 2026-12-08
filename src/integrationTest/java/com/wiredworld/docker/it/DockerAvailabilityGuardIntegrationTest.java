package com.wiredworld.docker.it;

import org.junit.jupiter.api.Test;
import org.testcontainers.DockerClientFactory;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/** REQ-TST-03: DockerClientFactory reports daemon availability without throwing. */
class DockerAvailabilityGuardIntegrationTest {

    @Test
    void availabilityCheckDoesNotThrow() {
        assertDoesNotThrow(() -> DockerClientFactory.instance().isDockerAvailable());
    }
}
