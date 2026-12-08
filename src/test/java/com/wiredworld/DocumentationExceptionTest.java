package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-BRW-19: the documentation names the admin browser as the exception. */
class DocumentationExceptionTest {

    @Test
    void adminBrowserDocumentedAsException() throws Exception {
        assertTrue(Files.exists(Path.of("README.md")), "README.md must exist");
        String readme = Files.readString(Path.of("README.md"));
        assertTrue(readme.toLowerCase().contains("admin"), "README must mention the admin browser");
    }
}
