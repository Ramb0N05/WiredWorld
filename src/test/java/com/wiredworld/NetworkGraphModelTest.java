package com.wiredworld;

import com.wiredworld.core.CableGraph;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-GRAPH-03: undirected graph over long-encoded positions; two computers over one cable. */
class NetworkGraphModelTest {

    @Test
    void twoComputersOverOneCable() {
        CableGraph graph = new CableGraph();
        long computerA = 1000L;
        long computerB = 2000L;
        long cable = 1500L;
        graph.addDeviceNode(computerA);
        graph.addDeviceNode(computerB);
        graph.addNode(cable);
        graph.addEdge(computerA, cable);
        graph.addEdge(cable, computerB);
        assertTrue(graph.hasEdge(computerA, cable));
        assertTrue(graph.hasEdge(cable, computerB));
        assertEquals(1, graph.islandsOf(Set.of(computerA, computerB)).size());
        assertTrue(graph.isDeviceNode(computerA));
    }
}
