package com.wiredworld;

import com.wiredworld.core.CableGraph;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** REQ-GRAPH-04: islands via ConnectivityInspector induced subgraph per network ID. */
class IslandConnectivityTest {

    @Test
    void threeComputersOneSeparateStrand() {
        CableGraph graph = new CableGraph();
        long a = 1L, b = 2L, c = 3L, cable = 10L;
        graph.addDeviceNode(a);
        graph.addDeviceNode(b);
        graph.addDeviceNode(c);
        graph.addNode(cable);
        graph.addEdge(a, cable);
        graph.addEdge(cable, b);
        List<Set<Long>> islands = graph.islandsOf(Set.of(a, b, c));
        assertEquals(2, islands.size());
        assertTrue(islands.stream().anyMatch(s -> s.equals(Set.of(a, b))));
        assertTrue(islands.stream().anyMatch(s -> s.equals(Set.of(c))));
    }
}
