package cs1501_p4;

/**
 * Edge class for representing connections in the network
 */
public class Edge {
    private int v1;           // First vertex
    private int v2;           // Second vertex
    private String cableType; // "optical" or "copper"
    private int bandwidth;    // in megabits per second
    private int length;       // in meters
    private double latency;   // in seconds
    // Constants for data transmission speeds
    private static final double COPPER_SPEED = 230000000.0;  // meters per second
    private static final double OPTICAL_SPEED = 200000000.0; // meters per second
    
    /**
     * Constructor for Edge
     * 
     * @param v1 First vertex
     * @param v2 Second vertex
     * @param cableType Type of cable ("optical" or "copper")
     * @param bandwidth Bandwidth in megabits per second
     * @param length Length in meters
     */
    public Edge(int v1, int v2, String cableType, int bandwidth, int length) {
        this.v1 = v1;
        this.v2 = v2;
        this.cableType = cableType;
        this.bandwidth = bandwidth;
        this.length = length;
        // Calculate latency based on cable type and length
        if (cableType.equals("copper")) {
            this.latency = length / COPPER_SPEED;
        } else { // optical
            this.latency = length / OPTICAL_SPEED;
        }
    }
    /**
     * Get the first vertex
     * @return First vertex
     */
    public int getV1() {
        return v1;
    }

    /**
     * Get the second vertex
     * @return Second vertex
     */
    public int getV2() {
        return v2;
    }

    /**
     * Get the other endpoint given one endpoint
     * @param v One endpoint
     * @return The other endpoint
     */
    public int getOtherEndpoint(int v) {
        if (v == v1) return v2;
        else if (v == v2) return v1;
        else throw new IllegalArgumentException("Vertex is not an endpoint of this edge");
    }

    /**
     * Get the cable type
     * @return Cable type ("optical" or "copper")
     */
    public String getCableType() {
        return cableType;
    }

    /**
     * Check if the cable is copper
     * @return true if copper, false otherwise
     */
    public boolean isCopper() {
        return cableType.equals("copper");
    }

    /**
     * Get the bandwidth
     * @return Bandwidth in megabits per second
     */
    public int getBandwidth() {
        return bandwidth;
    }

    /**
     * Get the length
     * @return Length in meters
     */
    public int getLength() {
        return length;
    }

    /**
     * Get the latency
     * @return Latency in seconds
     */
    public double getLatency() {
        return latency;
    }

    /**
     * String representation of the edge
     */
    @Override
    public String toString() {
        return "Edge(" + v1 + "-" + v2 + ", " + cableType + ", " + 
               bandwidth + " Mbps, " + length + "m, " + latency + "s)";
    }

    /**
     * Check if this edge equals another edge (undirected)
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Edge other = (Edge) obj;
        return (v1 == other.v1 && v2 == other.v2) || 
               (v1 == other.v2 && v2 == other.v1);
    }
}