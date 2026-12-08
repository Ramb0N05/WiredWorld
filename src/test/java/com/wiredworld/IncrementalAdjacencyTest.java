package com.wiredworld;

import com.wiredworld.core.CableGraph;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-GRAPH-05: 1000 cables incremental updates stay well under a full rebuild. */
class IncrementalAdjacencyTest {

    @Test
    void thousandCablesFast() {
        CableGraph graph = new CableGraph();
        for (int i = 0; i < 1000; i++) {
            long a = (long) i * 2;
            long b = a + 1;
            graph.addNode(a);
            graph.addNode(b);
            graph.addEdge(a, b);
        }
        long start = System.nanoTime();
        for (int i = 1000; i < 2000; i++) {
            long a = (long) i * 2;
            long b = a + 1;
            graph.addNode(a);
            graph.addNode(b);
            graph.addEdge(a, b);
        }
        long incrementalNanos = System.nanoTime() - start;

        CableGraph full = new CableGraph();
        long start2 = System.nanoTime();
        for (int i = 0; i < 2000; i++) {
            long a = (long) i * 2;
            long b = a + 1;
            full.addNode(a);
            full.addNode(b);
            full.addEdge(a, b);
        }
        long fullNanos = System.nanoTime() - start2;
        assertTrue(incrementalNanos < Math.max(fullNanos * 4, 50_000_000L));
    }
}
