package cs1501_p4;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class NetAnalysis implements NetAnalysis_Inter {
    private Graph graph;
    public NetAnalysis(String filename) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            // Read number of vertices
            int V = Integer.parseInt(reader.readLine());
            graph = new Graph(V);
            // Read edges
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\s+");
                if (parts.length == 5) {
                    int v1 = Integer.parseInt(parts[0]);
                    int v2 = Integer.parseInt(parts[1]);
                    String cableType = parts[2];
                    int bandwidth = Integer.parseInt(parts[3]);
                    int length = Integer.parseInt(parts[4]);
                    
                    graph.addEdge(v1, v2, cableType, bandwidth, length);
                }
            }
            reader.close();
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Error parsing number: " + e.getMessage());
        }
    }
    
    @Override
    public ArrayList<Integer> lowestLatencyPath(int u, int w) {
        return graph.findLowestLatencyPath(u, w);
    }
    
    @Override
    public int bandwidthAlongPath(ArrayList<Integer> path) {
        return graph.calculateBandwidth(path);
    }

    @Override
    public boolean copperOnlyConnected() {
        // Create a graph with only copper edges
        Graph copperGraph = new Graph(graph.getV());
        // Add only copper edges to the copper graph
        for (int v = 0; v < graph.getV(); v++) {
            for (Edge edge : graph.getAdj(v)) {
                if (edge.isCopper() && edge.getV1() == v) { // Add each edge only once
                    copperGraph.addEdge(edge.getV1(), edge.getV2(), edge.getCableType(), 
                                       edge.getBandwidth(), edge.getLength());
                }
            }
        }
        // Check if the copper graph is connected using BFS
        return isConnected(copperGraph);
    }
    
    @Override
    public boolean connectedTwoVertFail() {
        int V = graph.getV();
        // If there are less than 4 vertices, removing 2 would disconnect the graph
        if (V <= 3) {
            return false;
        }
        // Try removing each pair of vertices
        for (int i = 0; i < V; i++) {
            for (int j = i + 1; j < V; j++) {
                // Skip the vertices i and j and check if the remaining graph is connected
                if (!isConnectedWithoutVertices(i, j)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    @Override
    public ArrayList<STE> lowestAvgLatST() {
        int V = graph.getV();
        ArrayList<STE> mst = new ArrayList<>();
        // ArrayList-based priority queue for Prim's algorithm
        ArrayList<EdgeWithLatency> pq = new ArrayList<>();
        // Track visited vertices
        boolean[] visited = new boolean[V];
        // Start from vertex 0
        visited[0] = true;
        // Add all edges from vertex 0 to the priority queue
        for (Edge edge : graph.getAdj(0)) {
            pq.add(new EdgeWithLatency(edge));
        }
        // Process edges until we have V-1 edges in the MST
        while (mst.size() < V - 1 && !pq.isEmpty()) {
            // Find the edge with minimum latency
            EdgeWithLatency current = removeMin(pq);
            Edge edge = current.edge;
            int v1 = edge.getV1();
            int v2 = edge.getV2();
            // Find the unvisited vertex
            int nextVertex = visited[v1] ? v2 : v1;
            // If both vertices are visited, skip this edge
            if (visited[v1] && visited[v2]) {
                continue;
            }
            // Add edge to MST
            mst.add(new STE(v1, v2));
            // Mark the next vertex as visited
            visited[nextVertex] = true;
            // Add all edges from the next vertex to the priority queue
            for (Edge e : graph.getAdj(nextVertex)) {
                int other = e.getOtherEndpoint(nextVertex);
                if (!visited[other]) {
                    pq.add(new EdgeWithLatency(e));
                }
            }
        }
        return mst;
    }

    private EdgeWithLatency removeMin(ArrayList<EdgeWithLatency> list) {
        if (list.isEmpty()) {
            return null;
        }
        int minIndex = 0;
        EdgeWithLatency minEdge = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            EdgeWithLatency current = list.get(i);
            if (current.compareTo(minEdge) < 0) {
                minEdge = current;
                minIndex = i;
            }
        }
        list.remove(minIndex);
        return minEdge;
    }

    private boolean isConnected(Graph g) {
        int V = g.getV();
        boolean[] visited = new boolean[V];
        ArrayList<Integer> queue = new ArrayList<>();
        // Start BFS from vertex 0
        visited[0] = true;
        queue.add(0);
        while (!queue.isEmpty()) {
            int v = queue.remove(0);
            for (Edge edge : g.getAdj(v)) {
                int w = edge.getOtherEndpoint(v);
                if (!visited[w]) {
                    visited[w] = true;
                    queue.add(w);
                }
            }
        }
        // Check if all vertices are visited
        for (boolean v : visited) {
            if (!v) {
                return false;
            }
        }
        return true;
    }

    private boolean isConnectedWithoutVertices(int v1, int v2) {
        int V = graph.getV();
        boolean[] visited = new boolean[V];
        ArrayList<Integer> queue = new ArrayList<>();
        // Mark the removed vertices as visited to skip them
        visited[v1] = true;
        visited[v2] = true;
        // Find the first unvisited vertex to start BFS
        int start = -1;
        for (int i = 0; i < V; i++) {
            if (!visited[i]) {
                start = i;
                break;
            }
        }
        // If all vertices are removed, the graph is connected (trivially)
        if (start == -1) {
            return true;
        }
        // Start BFS from the first unvisited vertex
        visited[start] = true;
        queue.add(start);
        while (!queue.isEmpty()) {
            int v = queue.remove(0);
            for (Edge edge : graph.getAdj(v)) {
                int w = edge.getOtherEndpoint(v);
                if (!visited[w]) {
                    visited[w] = true;
                    queue.add(w);
                }
            }
        }
        // Check if all vertices (except the removed ones) are visited
        for (int i = 0; i < V; i++) {
            if (!visited[i]) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Helper class for Prim's algorithm
     */
    private class EdgeWithLatency implements Comparable<EdgeWithLatency> {
        Edge edge;
        public EdgeWithLatency(Edge edge) {
            this.edge = edge;
        }
        
        @Override
        public int compareTo(EdgeWithLatency other) {
            return Double.compare(this.edge.getLatency(), other.edge.getLatency());
        }
    }
}