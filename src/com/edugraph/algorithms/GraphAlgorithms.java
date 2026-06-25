package com.edugraph.algorithms;

import com.edugraph.graph.CourseGraph;
import com.edugraph.graph.CourseGraph.Edge;

import java.util.*;

/**
 * Collection of graph algorithm implementations:
 *   BFS, DFS, Topological Sort, Dijkstra, Bellman-Ford, Floyd-Warshall.
 */
public class GraphAlgorithms {

    // ── BFS ───────────────────────────────────────────────────────────────────
    /**
     * Breadth-First Search from a source node.
     * Returns nodes in BFS visit order.
     * Time Complexity: O(V + E)
     */
    public static List<String> bfs(CourseGraph graph, String source) {
        List<String>  visited = new ArrayList<>();
        Set<String>   seen    = new HashSet<>();
        Queue<String> queue   = new LinkedList<>();

        queue.add(source); seen.add(source);
        while (!queue.isEmpty()) {
            String node = queue.poll();
            visited.add(node);
            for (Edge e : graph.getNeighbors(node)) {
                if (!seen.contains(e.to)) {
                    seen.add(e.to);
                    queue.add(e.to);
                }
            }
        }
        return visited;
    }

    // ── DFS ───────────────────────────────────────────────────────────────────
    /**
     * Depth-First Search from a source node.
     * Time Complexity: O(V + E)
     */
    public static List<String> dfs(CourseGraph graph, String source) {
        List<String> visited = new ArrayList<>();
        Set<String>  seen    = new HashSet<>();
        dfsRec(graph, source, seen, visited);
        return visited;
    }

    private static void dfsRec(CourseGraph graph, String node,
                                Set<String> seen, List<String> visited) {
        seen.add(node);
        visited.add(node);
        for (Edge e : graph.getNeighbors(node)) {
            if (!seen.contains(e.to)) dfsRec(graph, e.to, seen, visited);
        }
    }

    // ── Topological Sort ──────────────────────────────────────────────────────
    /**
     * Kahn's algorithm for topological ordering of courses.
     * Returns empty list if cycle detected.
     * Time Complexity: O(V + E)
     */
    public static List<String> topologicalSort(CourseGraph graph) {
        Map<String, Integer> inDegree = new HashMap<>();
        for (String node : graph.getAllNodes()) inDegree.put(node, 0);
        for (String node : graph.getAllNodes())
            for (Edge e : graph.getNeighbors(node))
                inDegree.merge(e.to, 1, Integer::sum);

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet())
            if (e.getValue() == 0) queue.add(e.getKey());

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String node = queue.poll();
            result.add(node);
            for (Edge e : graph.getNeighbors(node)) {
                inDegree.merge(e.to, -1, Integer::sum);
                if (inDegree.get(e.to) == 0) queue.add(e.to);
            }
        }
        return result;  // size < V → cycle
    }

    // ── Dijkstra ──────────────────────────────────────────────────────────────
    /**
     * Shortest path from source to all reachable nodes (non-negative weights).
     * Time Complexity: O((V + E) log V)
     */
    public static Map<String, Integer> dijkstra(CourseGraph graph, String source) {
        Map<String, Integer> dist = new HashMap<>();
        for (String n : graph.getAllNodes()) dist.put(n, Integer.MAX_VALUE);
        dist.put(source, 0);

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        List<String> nodeList = graph.getNodeList();
        pq.offer(new int[]{0, graph.indexOf(source)});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int d = curr[0], u = curr[1];
            String uName = nodeList.get(u);
            if (d > dist.getOrDefault(uName, Integer.MAX_VALUE)) continue;

            for (Edge e : graph.getNeighbors(uName)) {
                int newDist = dist.get(uName) + e.weight;
                if (newDist < dist.getOrDefault(e.to, Integer.MAX_VALUE)) {
                    dist.put(e.to, newDist);
                    pq.offer(new int[]{newDist, graph.indexOf(e.to)});
                }
            }
        }
        return dist;
    }

    // ── Bellman-Ford ──────────────────────────────────────────────────────────
    /**
     * Single-source shortest paths; handles negative weights.
     * Returns null if negative cycle detected.
     * Time Complexity: O(V * E)
     */
    public static Map<String, Integer> bellmanFord(CourseGraph graph, String source) {
        Map<String, Integer> dist = new HashMap<>();
        for (String n : graph.getAllNodes()) dist.put(n, Integer.MAX_VALUE / 2);
        dist.put(source, 0);

        int V = graph.nodeCount();
        // Relax V-1 times
        for (int i = 0; i < V - 1; i++) {
            for (String u : graph.getAllNodes()) {
                if (dist.get(u) == Integer.MAX_VALUE / 2) continue;
                for (Edge e : graph.getNeighbors(u)) {
                    int newDist = dist.get(u) + e.weight;
                    if (newDist < dist.get(e.to)) dist.put(e.to, newDist);
                }
            }
        }
        // Check for negative cycles
        for (String u : graph.getAllNodes()) {
            for (Edge e : graph.getNeighbors(u)) {
                if (dist.get(u) + e.weight < dist.get(e.to)) return null;
            }
        }
        return dist;
    }

    // ── Floyd-Warshall ────────────────────────────────────────────────────────
    /**
     * All-pairs shortest paths.
     * Time Complexity: O(V^3)
     */
    public static int[][] floydWarshall(CourseGraph graph) {
        int[][] dist = graph.toMatrix();
        int n = dist.length;
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (dist[i][k] != Integer.MAX_VALUE / 2 &&
                        dist[k][j] != Integer.MAX_VALUE / 2)
                        dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
        return dist;
    }
}
