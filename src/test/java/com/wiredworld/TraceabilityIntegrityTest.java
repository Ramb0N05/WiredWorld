package com.wiredworld;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-TST-06: every REQ-ID appears exactly once in tests/TRACEABILITY.md. */
class TraceabilityIntegrityTest {

    @Test
    void everyReqIdListedExactlyOnce() throws Exception {
        String md = Files.readString(Path.of("tests/TRACEABILITY.md"));
        md = md.lines().filter(l -> l.startsWith("| REQ-")).reduce("", (a, b) -> a + "\n" + b);
        Matcher m = Pattern.compile("^\\| (REQ-[A-Z]+-[0-9]+(?:[.][0-9]+)?) \\|", Pattern.MULTILINE).matcher(md);
        Set<String> ids = new HashSet<>();
        int count = 0;
        while (m.find()) {
            String id = m.group();
            assertTrue(ids.add(id), "duplicate REQ-ID in TRACEABILITY.md: " + id);
            count++;
        }
        assertTrue(count >= 140, "expected at least 140 REQ-IDs, found " + count);
    }
}
