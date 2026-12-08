package com.wiredworld.core;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.jgrapht.Graph;
import org.jgrapht.graph.SimpleGraph;
import org.jgrapht.alg.connectivity.ConnectivityInspector;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Undirected cable graph over long-encoded block positions (REQ-GRAPH-03).
 * Physical adjacency is kept in fastutil structures (REQ-GRAPH-05) and the
 * JGraphT graph is derived from them. Device blocks and switch primary
 * positions are the nodes; cable connections are the edges.
 */
public final class CableGraph {

    private final Long2ObjectOpenHashMap<LongOpenHashSet> adjacency = new Long2ObjectOpenHashMap<>();
    private final LongOpenHashSet deviceNodes = new LongOpenHashSet();
    private final Graph<Long, Object> graph = new SimpleGraph<>(Object.class);

    public synchronized void addNode(long pos) {
        ensureVertex(pos);
    }

    public synchronized void addDeviceNode(long pos) {
        deviceNodes.add(pos);
        ensureVertex(pos);
    }

    public synchronized void removeNode(long pos) {
        deviceNodes.remove(pos);
        LongOpenHashSet neighbors = adjacency.remove(pos);
        if (neighbors != null) {
            for (long other : neighbors) {
                LongOpenHashSet otherSet = adjacency.get(other);
                if (otherSet != null) {
                    otherSet.remove(pos);
                }
            }
        }
        if (graph.containsVertex(pos)) {
            graph.removeVertex(pos);
        }
    }

    public synchronized void addEdge(long a, long b) {
        ensureVertex(a);
        ensureVertex(b);
        if (!graph.containsEdge(a, b)) {
            graph.addEdge(a, b);
        }
        adjacency.computeIfAbsent(a, k -> new LongOpenHashSet()).add(b);
        adjacency.computeIfAbsent(b, k -> new LongOpenHashSet()).add(a);
    }

    public synchronized void removeEdge(long a, long b) {
        if (graph.containsEdge(a, b)) {
            graph.removeEdge(a, b);
        }
        LongOpenHashSet setA = adjacency.get(a);
        if (setA != null) {
            setA.remove(b);
        }
        LongOpenHashSet setB = adjacency.get(b);
        if (setB != null) {
            setB.remove(a);
        }
    }

    public synchronized boolean hasEdge(long a, long b) {
        return graph.containsEdge(a, b);
    }

    public synchronized boolean isDeviceNode(long pos) {
        return deviceNodes.contains(pos);
    }

    public synchronized Set<Long> deviceNodes() {
        return new LongOpenHashSet(deviceNodes);
    }

    private void ensureVertex(long pos) {
        if (!graph.containsVertex(pos)) {
            graph.addVertex(pos);
        }
    }

    /**
     * Computes the islands (connected components) of the given device positions
     * using the JGraphT ConnectivityInspector (REQ-GRAPH-04).
     */
    public synchronized List<Set<Long>> islandsOf(Set<Long> devicePositions) {
        ConnectivityInspector<Long, Object> inspector = new ConnectivityInspector<>(graph);
        List<Set<Long>> result = new ArrayList<>();
        for (Set<Long> component : inspector.connectedSets()) {
            Set<Long> devices = new LinkedHashSet<>();
            for (long pos : component) {
                if (devicePositions.contains(pos)) {
                    devices.add(pos);
                }
            }
            if (!devices.isEmpty()) {
                result.add(devices);
            }
        }
        return result;
    }
}
