package packaging;

/**
 * Graph interface for graph operations
 * @param <V> the vertex type
 */

// This file is for contract for all graph operations
// get, add bla bla bla...
public interface Graph<V> { 
    //<> mean for generic type it allow to past in any data type (teacher mention before)
    
    // return number of vertice / nodes
    public int getSize();
    
    // vertices = nodes 
    public java.util.List<V> getVertices();
    
    public V getVertex(int index);
    
    public int getIndex(V v);
    
    public java.util.List<Integer> getNeighbors(int index);
    
    public void printEdges();
    
    public boolean addVertex(V v);
    public boolean removeVertex(V vertex);
    // for add edge between vertices / nodes
    public boolean addEdge(int u, int v);
    public boolean removeEdge(int u, int v);
    
    // Removed bfs method since it's not used in this project
}
