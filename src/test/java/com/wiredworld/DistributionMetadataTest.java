package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-STD-08: distribution metadata names CurseForge and GitHub as the only channels. */
class DistributionMetadataTest {

    @Test
    void distributionChannelsNamed() throws Exception {
        String readme = Files.exists(Path.of("README.md")) ? Files.readString(Path.of("README.md")) : "";
        assertTrue(readme.contains("CurseForge"), "CurseForge channel must be named in README");
        assertTrue(readme.contains("GitHub"), "GitHub channel must be named in README");
    }
}
