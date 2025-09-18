package packaging;

import java.util.ArrayList;
import java.util.List;

/**
 * @param <V> the vertex type
 */
// abstract base class for the graph implementations
// DFS and UCS code would be here 
public abstract class AbstractGraph<V> implements Graph<V> {
    protected List<V> vertices = new ArrayList<>(); // Store nodes
    protected List<List<Edge>> neighbors = new ArrayList<>(); 
    // adjacency list use to store each node has a list of outgoing edges(path)
    
    protected AbstractGraph() {
    }

    // Constructor using array of nodes and edge pairs
    protected AbstractGraph(V[] vertices, int[][] edges) {
        for (V vertice : vertices) {
            addVertex(vertice);
        }
        createAdjacencyLists(edges, vertices.length);
    }
    
    // Constructor using list of nodes and list of edges
    protected AbstractGraph(List<V> vertices, List<Edge> edges) {
        for (int i = 0; i < vertices.size(); i++) {
            addVertex(vertices.get(i));
        }
        createAdjacencyLists(edges, vertices.size());
    }
    
    private void createAdjacencyLists(int[][] edges, int numberOfVertices) {
        for (int i = 0; i < edges.length; i++) {
            addEdge(edges[i][0], edges[i][1]);
        }
    }

    private void createAdjacencyLists(List<Edge> edges, int numberOfVertices) {
        for (Edge edge : edges) {
            addEdge(edge.u, edge.v);
        }
    }
    
    @Override
    public int getSize() {
        return vertices.size(); // Number of nodes
    }
    
    @Override
    public List<V> getVertices() {
        return vertices; // Return all nodes
    }
    
    @Override
    public V getVertex(int index) {
        return vertices.get(index); // get node by index
    }
    
    @Override
    public int getIndex(V v) {
        return vertices.indexOf(v); // get index of a node
    }

    // Get neighbors of a nodes 
    public List<Integer> getNeighbors(int index) {
        List<Integer> result = new ArrayList<>();
        for (Edge e : neighbors.get(index)) {
            result.add(e.v);
        }
        return result;
    }
    
    public int getDegree(int v) {
        return neighbors.get(v).size(); // number of edges from node v 
    }
    
    // print adjacency list for all nodes
    @Override
    public void printEdges() {
        for (int u = 0; u < neighbors.size(); u++) {
            System.out.print(getVertex(u) + " (" + u + "): ");
            for (Edge e : neighbors.get(u)) {
                System.out.print("(" + getVertex(e.u) + ", " + getVertex(e.v) + ") ");
            }
            System.out.println();
        }
    }
    
    public void clear() {
        vertices.clear();
        neighbors.clear();
    }
    
    // Add a new vertex
    @Override 
    public boolean addVertex(V vertex) {
        boolean added = false;
        if (!vertices.contains(vertex)) { // check before add and add if the vertex does not already exist
            vertices.add(vertex);
            neighbors.add(new ArrayList<Edge>()); // Initialize adjacency list
            added = true; // mean success
        }
        return added; //true condition
    }
    
    // Add edge (object version)
    protected boolean addEdge(Edge e) {
        // Checking is the starting nodes index is valid or not 
        if (e.u < 0 || e.u > getSize() - 1) { 
            throw new IllegalArgumentException("No such index: " + e.u);
        }
        
        // only add the edge(path) if it does not already exist in u's adjacency list(current node)
        if (!neighbors.get(e.u).contains(e)) {
            neighbors.get(e.u).add(e); // add edge
            return true; // success add
        } else {
            return false; // edge already exist
        }
    }
    
    // Add edge (by vertex index)
    @Override
    public boolean addEdge(int u, int v) {
        return addEdge(new Edge(u, v)); 
         // create an edge object through new and pass it into addEdge mthod
    }

    @Override
    public boolean removeEdge(int u, int v) {
        if (u < 0 || u >= getSize() || v < 0 || v >= getSize()) {
            throw new IllegalArgumentException("Invalid vertex index");
        }
        return neighbors.get(u).remove(new Edge(u, v));
    }

    @Override
    public boolean removeVertex(V vertex) {
        int index = getIndex(vertex);
        if (index == -1) {
            return false; // vertex not found
        }

        // 1. Remove the vertex from vertices list
        vertices.remove(index);
        // 2. Remove its adjacency list
        neighbors.remove(index);

        // 3. Update all remaining adjacency lists
        for (List<Edge> edgeList : neighbors) {
            // Remove any edge pointing to the deleted vertex
            edgeList.removeIf(e -> e.v == index);

            // Reindex edges (since vertex indices shifted after removal)
            for (Edge e : edgeList) {
                if (e.u > index) e.u--; // shift start index
                if (e.v > index) e.v--; // shift end index
            }
        }
        return true;
    }
 
    // DFS that stops once target/goal state is found
    public Tree dfsToTarget(int start, int end) {
        List<Integer> searchOrder = new ArrayList<>(); // store visited node
        int[] parent = new int[vertices.size()]; //parent array 
        for (int i = 0; i < parent.length; i++) {
            parent[i] = -1; // same initialize purpose 
        }
        boolean[] isVisited = new boolean[vertices.size()]; // same
        dfsToTargetRecursive(start, end, parent, searchOrder, isVisited);// perform to goal state dfs
        return new Tree(start, parent, searchOrder); // return search tree at initial state (start node)
    }
    
    // Recursive helper for dfsToTarget it call at previous method you guys can see it 
    private boolean dfsToTargetRecursive(int current, int target, int[] parent, 
                                       List<Integer> searchOrder, boolean[] isVisited) {
        searchOrder.add(current); // record the current node in search order 
        isVisited[current] = true; //mark current node as visited 
        
        // if current node is the goal then stop
        if (current == target) {
            return true; // Found target
        }
        
        // if no explore it neighbour
        for (Edge e : neighbors.get(current)) {
            if (!isVisited[e.v]) { // check is it visited 
                parent[e.v] = current; // record down the parent 
                //recursive method for explore it neighbour 
                if (dfsToTargetRecursive(e.v, target, parent, searchOrder, isVisited)) {
                    return true; // Stop if found
                }
            }
        }
        return false;// goal is not found in the path (explore until deeper path )
    }
    
    //USC algo method
    // Find shortest path using Dijkstra’s algorithm(USC)
    public Tree findShortestDistancePath(int start, int end) {
        double[] distances = new double[vertices.size()]; // shortest distance of each node
        int[] parent = new int[vertices.size()]; // store parent of each node 
        boolean[] visited = new boolean[vertices.size()]; // track visited node
        
        // Initialize distances and parents
        for (int i = 0; i < vertices.size(); i++) {
            distances[i] = Double.MAX_VALUE;
            parent[i] = -1;
        }
        distances[start] = 0;
        
        // Main loop of Dijkstra’s algorithm
        // use to repeat |v| -1 time 
        for (int count = 0; count < vertices.size() - 1; count++) {
            // pick the unvisited vertex with the smallest distance
            int minIndex = -1;
            double minDistance = Double.MAX_VALUE;
            for (int v = 0; v < vertices.size(); v++) {
                if (!visited[v] && distances[v] < minDistance) {
                    minDistance = distances[v];
                    minIndex = v;
                }
            }
            
               // if no reachable vertex left, stop
            if (minIndex == -1) break;
            visited[minIndex] = true; // mark the chosen node as visited
            
            // Update neighbors distance if found the path 
            for (Edge e : neighbors.get(minIndex)) {
                if (!visited[e.v]) {
                    // get the weight of edges (current to next)
                    double weight = ((WeightedGraph<V>) this).getWeight(minIndex, e.v);
                    // provide shorter path 
                    if (distances[minIndex] + weight < distances[e.v]) {
                        distances[e.v] = distances[minIndex] + weight; // update the distance 
                        parent[e.v] = minIndex;
                    }
                }
            }
        }
        
        // Build path tree
        List<Integer> path = new ArrayList<>();
        int current = end;
        while (current != -1) {
            path.add(0, current);
            current = parent[current];
        }
        return new Tree(start, parent, path);
    }
    
    // Recursive DFS helper
    private void dfs(int u, int[] parent, List<Integer> searchOrder,
        boolean[] isVisited) {
        searchOrder.add(u);
        isVisited[u] = true;
        for (Edge e : neighbors.get(u)) {
            if (!isVisited[e.v]) {
                parent[e.v] = u;
                dfs(e.v, parent, searchOrder, isVisited);
            }
        }
    }
    


    // Inner class for edge representation
    public static class Edge {
        public int u; // Start vertex
        public int v; // End vertex

        public Edge(int u, int v) {
            this.u = u;
            this.v = v;
        }

        @Override
        public boolean equals(Object o) {
            return u == ((Edge) o).u && v == ((Edge) o).v;
        }
    }

    // Inner class representing a DFS/BFS search tree
    public class Tree {
        private int root; // Root of the tree
        private int[] parent; // Parent of each vertex
        private List<Integer> searchOrder; // Order of vertices visited
        
        public Tree(int root, int[] parent, List<Integer> searchOrder) {
            this.root = root;
            this.parent = parent;
            this.searchOrder = searchOrder;
        }
        
        public int getRoot() { return root; }
        public int getParent(int v) { return parent[v]; }
        public List<Integer> getSearchOrder() { return searchOrder; }
        public int getNumberOfVerticesFound() { return searchOrder.size(); }
        
        // Get path from vertex back to root
        public List<V> getPath(int index) {
            ArrayList<V> path = new ArrayList<>();
            do {
                path.add(vertices.get(index));
                index = parent[index];
            } while (index != -1);
            return path;
        }
        
        // Print path from root to given vertex
        public void printPath(int index) {
            List<V> path = getPath(index);
            System.out.print("A path from " + vertices.get(root) + " to " + vertices.get(index) + ": ");
            for (int i = path.size() - 1; i >= 0; i--) {
                System.out.print(path.get(i) + " ");
            }
        }
        
        // Print entire tree structure
        public void printTree() {
            System.out.println("Root is: " + vertices.get(root));
            System.out.print("Edges: ");
            for (int i = 0; i < parent.length; i++) {
                if (parent[i] != -1) {
                    System.out.print("(" + vertices.get(parent[i]) + ", "
                     + vertices.get(i) + ") ");
                }
            }
            System.out.println();
        }
    }
}
