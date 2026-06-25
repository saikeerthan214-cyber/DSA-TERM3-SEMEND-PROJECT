package com.edugraph.graph;

import java.util.*;

/**
 * Directed weighted graph representing course relationships.
 * Edges = prerequisite dependencies; weight = course difficulty.
 */
public class CourseGraph {

    private final Map<String, List<Edge>> adjList = new LinkedHashMap<>();
    private final Map<String, Integer>    nodeIndex = new LinkedHashMap<>();
    private final List<String>            nodes     = new ArrayList<>();

    // ── Edge ──────────────────────────────────────────────────────────────────
    public static class Edge {
        public final String to;
        public final int    weight;
        Edge(String to, int weight) { this.to = to; this.weight = weight; }
    }

    // ── Node Management ───────────────────────────────────────────────────────
    public void addNode(String courseId) {
        if (!adjList.containsKey(courseId)) {
            adjList.put(courseId, new ArrayList<>());
            nodeIndex.put(courseId, nodes.size());
            nodes.add(courseId);
        }
    }

    /** Adds a directed edge: from → to with given weight. */
    public void addEdge(String from, String to, int weight) {
        addNode(from); addNode(to);
        adjList.get(from).add(new Edge(to, weight));
    }

    /** Undirected version: adds edges both ways. */
    public void addUndirectedEdge(String a, String b, int weight) {
        addEdge(a, b, weight);
        addEdge(b, a, weight);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────
    public List<Edge>   getNeighbors(String id) {
        return adjList.getOrDefault(id, Collections.emptyList());
    }

    public Set<String>  getAllNodes()  { return adjList.keySet(); }
    public List<String> getNodeList() { return nodes; }
    public int          nodeCount()   { return nodes.size(); }
    public boolean      hasNode(String id) { return adjList.containsKey(id); }

    /** Converts graph to int[][] adjacency matrix (Integer.MAX_VALUE/2 = no edge). */
    public int[][] toMatrix() {
        int n = nodes.size();
        int[][] mat = new int[n][n];
        int INF = Integer.MAX_VALUE / 2;
        for (int[] row : mat) Arrays.fill(row, INF);
        for (int i = 0; i < n; i++) mat[i][i] = 0;

        for (Map.Entry<String, List<Edge>> entry : adjList.entrySet()) {
            int u = nodeIndex.get(entry.getKey());
            for (Edge e : entry.getValue()) {
                int v = nodeIndex.get(e.to);
                mat[u][v] = Math.min(mat[u][v], e.weight);
            }
        }
        return mat;
    }

    public String nodeAt(int index) { return nodes.get(index); }
    public int    indexOf(String id) { return nodeIndex.getOrDefault(id, -1); }
}
