package packaging;

import java.util.List;
import java.util.ArrayList;

/**
 * WeightedGraph class that extends AbstractGraph to support weighted edges
 * @param <V> the vertex type
 */
// extend the abstract class to support the edges which is distance 
public class WeightedGraph<V> extends AbstractGraph<V> {
    
    public WeightedGraph() {
        super();
    }
    
    public WeightedGraph(V[] vertices, int[][] edges) {
        super(vertices, edges);
    }
    
    public WeightedGraph(List<V> vertices, List<Edge> edges) {
        super(vertices, edges);
    }
    
    /**
     * Add a bidirectional weighted edge between node u and v
     * This automatically creates edges in both directions
     * @param u mean first vertex index
     * @param v mean second vertex index
     * @param weight distance in km
     * @return true if edges were added successfully
     */
    public boolean addEdge(int u, int v, double weight) {
        // add edge from u to v
        boolean added1 = addEdge(new WeightedEdge(u, v, weight));
        // add edge from v to u (bidirectional)
        boolean added2 = addEdge(new WeightedEdge(v, u, weight));
        return added1 && added2;
    }
    
    /**
     * Get the weight of an edge between node u and v
     * @param u mean start vertex index
     * @param v mean end vertex index
     * @return weight of the edge, or Double.MAX_VALUE if no edge exists
     */
    // get weighted between nodes
    public double getWeight(int u, int v) {
        for (Edge e : neighbors.get(u)) { //search and get neighbour of u
            if (e.v == v) { // check and found a edges able go to particular node v
                return ((WeightedEdge) e).weight; //return distance 
            }
        }
        return Double.MAX_VALUE; //if unable to find a path to goal state, system would return ifinity
    }

    @Override
    public boolean removeEdge(int u, int v) {
    
        boolean removed1 = neighbors.get(u).removeIf(edge -> edge.v == v);
    
        boolean removed2 = neighbors.get(v).removeIf(edge -> edge.v == u);
    
    return removed1 && removed2;
}

@Override
public boolean removeVertex(V vertex) {
    int index = getIndex(vertex);
    if (index == -1) {
        return false; // Vertex not found
    }

    // Remove the vertex from the vertices list
    vertices.remove(index);
    // Remove its adjacency list
    neighbors.remove(index);

    // Remove all edges pointing to the deleted vertex from other lists
    for (List<Edge> edgeList : neighbors) {
        edgeList.removeIf(e -> e.v == index);
    }

    // Update the indices in the remaining edges
    for (List<Edge> edgeList : neighbors) {
        for (Edge e : edgeList) {
            if (e.u > index) e.u--;
            if (e.v > index) e.v--;
        }
    }
    return true;
    }
    
     
    // WeightedEdge class that extends Edge to include weight
    public static class WeightedEdge extends Edge {
        public double weight; //store distance 
        
        //constructor
        public WeightedEdge(int u, int v, double weight) {
            super(u, v);
            this.weight = weight;
        }
        
        @Override
        public boolean equals(Object o) {
            return super.equals(o) && weight == ((WeightedEdge) o).weight;
        }
        
        @Override
        public String toString() {
            return "(" + u + ", " + v + ", " + weight + ")";
        }
    }
    
    /**
     * Set the weight of an edge between node u and v
     * @param u mean start vertex index
     * @param v mean end vertex index
     * @param weight new weight value
     * @return true if edge exists and weight was updated
     */
    public boolean setWeight(int u, int v, double weight) {
        for (Edge e : neighbors.get(u)) {
            if (e.v == v) {
                ((WeightedEdge) e).weight = weight;
                // Also update the reverse edge for bidirectional consistency
                for (Edge reverseE : neighbors.get(v)) {
                    if (reverseE.v == u) {
                        ((WeightedEdge) reverseE).weight = weight;
                        break;
                    }
                }
                return true;
            }
        }
        return false;
    }
    
    /**
     * Find all possible paths between two vertices
     * @param start start vertex index
     * @param end end vertex index
     * @return list of all possible paths
     */
    public List<List<Integer>> findAllPaths(int start, int end) {
        List<List<Integer>> allPaths = new ArrayList<>();
        List<Integer> currentPath = new ArrayList<>();
        boolean[] visited = new boolean[vertices.size()];
        findAllPathsRecursive(start, end, currentPath, visited, allPaths);
        return allPaths;
    }
    
    private void findAllPathsRecursive(int current, int end, List<Integer> currentPath, 
                                     boolean[] visited, List<List<Integer>> allPaths) {
        visited[current] = true;
        currentPath.add(current);
        
        if (current == end) {
            allPaths.add(new ArrayList<>(currentPath));
        } else {
            for (Edge e : neighbors.get(current)) {
                if (!visited[e.v]) {
                    findAllPathsRecursive(e.v, end, currentPath, visited, allPaths);
                }
            }
        }
        
        visited[current] = false;
        currentPath.remove(currentPath.size() - 1);
    }
    
    @Override
    public void printEdges() {
        for (int u = 0; u < neighbors.size(); u++) {
            System.out.print(getVertex(u) + " (" + u + "): ");
            for (Edge e : neighbors.get(u)) {
                WeightedEdge we = (WeightedEdge) e;
                System.out.print("(" + getVertex(we.u) + ", " + getVertex(we.v) + ", " + we.weight + "km) ");
            }
            System.out.println();
        }
    }
}

/** 
 * Extra note for BigO I guest
 * Nodes O(N) and N mean for number of nodes (number of nodes append)
 * Edges O(E) and E is number of edges (distance)
 * Total would be O(N+E)
 */
