package packaging;


import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class SaveLoadUtils {

    private SaveLoadUtils() {}

    // Convert graph -> text
    public static String serialize(WeightedGraph<Hub> graph) {
        StringBuilder sb = new StringBuilder();
        sb.append("NODES\n");
        for (Hub h : graph.getVertices()) {
            sb.append(h.getName()).append("\n");
        }
        sb.append("EDGES\n");
        for (int u = 0; u < graph.getSize(); u++) {
            for (int v : graph.getNeighbors(u)) {
                if (u < v) { // write each undirected edge once
                    double w = graph.getWeight(u, v);
                    if (w != Double.MAX_VALUE) {
                        sb.append(graph.getVertex(u).getName()).append("\t")
                          .append(graph.getVertex(v).getName()).append("\t")
                          .append(w).append("\n");
                    }
                }
            }
        }
        return sb.toString();
    }

    // Save to file (UTF-8)
    public static void saveToFile(WeightedGraph<Hub> graph, Path path) throws Exception {
        Files.write(path, serialize(graph).getBytes(StandardCharsets.UTF_8));
    }

    // Load from file (UTF-8)
    public static WeightedGraph<Hub> loadFromFile(Path path) throws Exception {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        return parse(lines);
    }

    // Parse text -> new graph
    public static WeightedGraph<Hub> parse(List<String> lines) {
        WeightedGraph<Hub> g = new WeightedGraph<>();
        Map<String, Integer> nameToIndex = new HashMap<>();
        boolean inNodes = false, inEdges = false;

        for (String raw : lines) {
            if (raw == null) continue;
            String line = raw.trim();
            if (line.isEmpty()) continue;

            if (line.equalsIgnoreCase("NODES")) { inNodes = true;  inEdges = false; continue; }
            if (line.equalsIgnoreCase("EDGES")) { inNodes = false; inEdges = true;  continue; }

            if (inNodes) {
                Hub hub = new Hub(line);
                g.addVertex(hub);
                nameToIndex.put(line, g.getSize() - 1);
            } else if (inEdges) {
                String[] parts = line.split("\\t");
                if (parts.length < 3) continue;
                String from = parts[0], to = parts[1];
                double w = Double.parseDouble(parts[2]);

                Integer u = nameToIndex.get(from);
                Integer v = nameToIndex.get(to);
                if (u == null || v == null) {
                    throw new IllegalArgumentException("Edge refers to unknown node: " + line);
                }
                g.addEdge(u, v, w);
            }
        }
        return g;
    }
}
