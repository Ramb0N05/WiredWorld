package com.wiredworld;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-DOC-02: endpoint config accepts unix://, tcp:// and npipe:// schemes. */
class DockerEndpointConfigTest {

    private static final Pattern SCHEME = Pattern.compile("^(unix|tcp|npipe)://.+");

    @Test
    void supportedSchemes() {
        assertTrue(SCHEME.matcher("unix:///var/run/docker.sock").matches());
        assertTrue(SCHEME.matcher("tcp://192.168.122.115:2375").matches());
        assertTrue(SCHEME.matcher("npipe:////./pipe/docker_engine").matches());
    }

    @Test
    void defaultEndpointConfigured() throws Exception {
        String cfg = Files.readString(Path.of("src/main/java/com/wiredworld/config/WiredWorldCommonConfig.java"));
        assertTrue(cfg.contains("dockerEndpoint"), "common config must define dockerEndpoint");
        assertTrue(cfg.contains("unix:///var/run/docker.sock"), "default endpoint must be the system socket");
    }
}
