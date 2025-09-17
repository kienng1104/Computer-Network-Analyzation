package cs1501_p4;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Graph class for representing the network
 */
public class Graph {
    private int V;                          // Number of vertices
    private ArrayList<ArrayList<Edge>> adj; // Adjacency list
    /**
     * Constructor for creating an empty graph with V vertices
     * 
     * @param V Number of vertices
     */
    public Graph(int V) {
        this.V = V;
        adj = new ArrayList<>(V);
        
        // Initialize adjacency lists for all vertices
        for (int i = 0; i < V; i++) {
            adj.add(new ArrayList<>());
        }
    }

    /**
     * Get the number of vertices
     * 
     * @return Number of vertices
     */
    public int getV() {
        return V;
    }

    /**
     * Add an edge to the graph
     * 
     * @param v1 First vertex
     * @param v2 Second vertex
     * @param cableType Type of cable ("optical" or "copper")
     * @param bandwidth Bandwidth in megabits per second
     * @param length Length in meters
     */
    public void addEdge(int v1, int v2, String cableType, int bandwidth, int length) {
        Edge edge = new Edge(v1, v2, cableType, bandwidth, length);
        // Add edge to both adjacency lists (undirected graph)
        adj.get(v1).add(edge);
        adj.get(v2).add(edge);
    }

    /**
     * Get all edges connected to vertex v
     * 
     * @param v Vertex
     * @return List of edges
     */
    public ArrayList<Edge> getAdj(int v) {
        return adj.get(v);
    }

    /**
     * Find the lowest latency path between two vertices using Dijkstra's algorithm
     * 
     * @param src Source vertex
     * @param dest Destination vertex
     * @return List of vertices in the path, or null if no path exists
     */
    public ArrayList<Integer> findLowestLatencyPath(int src, int dest) {
        // Initialize distances to all vertices as infinity
        double[] dist = new double[V];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        // Initialize parent array to reconstruct path
        int[] parent = new int[V];
        Arrays.fill(parent, -1);
        // ArrayList-based priority queue for Dijkstra's algorithm
        ArrayList<VertexDistance> pq = new ArrayList<>();
        // Add source to priority queue and set its distance to 0
        dist[src] = 0;
        pq.add(new VertexDistance(src, 0));
        // Process vertices in priority queue
        while (!pq.isEmpty()) {
            // Find and remove the vertex with minimum distance
            VertexDistance current = removeMin(pq);
            int u = current.vertex;
            // If we've reached the destination, we can stop
            if (u == dest) {
                break;
            }
            // If this is not the shortest distance to u, skip
            if (current.distance > dist[u]) {
                continue;
            }
            // Check all neighbors of u
            for (Edge edge : adj.get(u)) {
                int v = edge.getOtherEndpoint(u);
                double latency = edge.getLatency();
                // If we found a shorter path to v
                if (dist[u] + latency < dist[v]) {
                    dist[v] = dist[u] + latency;
                    parent[v] = u;
                    pq.add(new VertexDistance(v, dist[v]));
                }
            }
        }
        // If destination is unreachable
        if (dist[dest] == Double.POSITIVE_INFINITY) {
            return null;
        }
        // Reconstruct path
        ArrayList<Integer> path = new ArrayList<>();
        for (int v = dest; v != -1; v = parent[v]) {
            path.add(v);
        }
        // Reverse path (from source to destination) without using Collections
        reverseArrayList(path);
        return path;
    }

    /**
     * Reverse an ArrayList without using Collections
     * 
     * @param list The ArrayList to reverse
     */
    private void reverseArrayList(ArrayList<Integer> list) {
        int left = 0;
        int right = list.size() - 1;
        
        while (left < right) {
            // Swap elements
            Integer temp = list.get(left);
            list.set(left, list.get(right));
            list.set(right, temp);
            
            // Move towards the middle
            left++;
            right--;
        }
    }

    /**
     * Find and remove the vertex with minimum distance from the list
     * 
     * @param list List of vertices with distances
     * @return Vertex with minimum distance
     */
    private VertexDistance removeMin(ArrayList<VertexDistance> list) {
        if (list.isEmpty()) {
            return null;
        }
        int minIndex = 0;
        VertexDistance minVertex = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            VertexDistance current = list.get(i);
            if (current.compareTo(minVertex) < 0) {
                minVertex = current;
                minIndex = i;
            }
        }
        list.remove(minIndex);
        return minVertex;
    }

    /**
     * Calculate the bandwidth along a path
     * 
     * @param path List of vertices in the path
     * @return Bandwidth in megabits per second, or -1 if path is invalid
     */
    public int calculateBandwidth(ArrayList<Integer> path) {
        if (path == null || path.size() < 2) {
            return -1;
        }
        int minBandwidth = Integer.MAX_VALUE;
        // Check each edge in the path
        for (int i = 0; i < path.size() - 1; i++) {
            int u = path.get(i);
            int v = path.get(i + 1);
            // Find the edge between u and v
            Edge edge = findEdge(u, v);
            if (edge == null) {
                return -1; // Invalid path
            }
            // Update minimum bandwidth
            minBandwidth = Math.min(minBandwidth, edge.getBandwidth());
        }
        return minBandwidth;
    }

    /**
     * Find the edge between two vertices
     * 
     * @param u First vertex
     * @param v Second vertex
     * @return Edge between u and v, or null if no such edge exists
     */
    private Edge findEdge(int u, int v) {
        for (Edge edge : adj.get(u)) {
            if (edge.getOtherEndpoint(u) == v) {
                return edge;
            }
        }
        return null;
    }

    /**
     * Helper class for Dijkstra's algorithm
     */
    private class VertexDistance implements Comparable<VertexDistance> {
        int vertex;
        double distance;
        
        public VertexDistance(int vertex, double distance) {
            this.vertex = vertex;
            this.distance = distance;
        }
        
        @Override
        public int compareTo(VertexDistance other) {
            return Double.compare(this.distance, other.distance);
        }
    }
}