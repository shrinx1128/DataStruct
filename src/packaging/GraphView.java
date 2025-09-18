package packaging;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Path;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.text.Text;

import java.util.List;

//GraphView class for visual representation of graphs
public class GraphView extends Pane { // extend pane for drawing node and edges
    // Canvas dimensions for distributed layout
    private final double canvasWidth = 1200;
    private final double canvasHeight = 900;
    private final double margin = 120; // margin from edges
    
    // Store positions to maintain consistency across refreshes
    private double[][] cachedPositions = null;
    private int cachedVertexCount = 0;

    public GraphView(Graph<? extends Displayable> graph) { // for basic graph
        clearPositionCache();
        displayGraph(graph);
    }
    
    public GraphView(WeightedGraph<? extends Displayable> graph) { // for weighted graph
        clearPositionCache();
        displayWeightedGraph(graph);
    }
    
    // Clear cached positions when graph structure changes
    private void clearPositionCache() {
        cachedPositions = null;
        cachedVertexCount = 0;
    }
    
    private void displayGraph(Graph<? extends Displayable> graph) {
        if (graph.getSize() == 0) {
            return;
        }
        List<? extends Displayable> vertices = graph.getVertices();
        
        // Calculate distributed positions for vertices
        double[][] positions = calculateDistributedPositions(graph.getSize());
        
        // Draw vertices at calculated positions
        for (int i = 0; i < graph.getSize(); i++) {
            drawVertex(vertices.get(i).getName(), positions[i][0], positions[i][1], i);
        }

        // Draw edges
        for (int i = 0; i < graph.getSize(); i++) {
            List<Integer> neighbors = graph.getNeighbors(i);

            for (int v : neighbors) {
                // Only draw edge once (avoid duplicate edges)
                if (i < v) {
                    drawEdge(positions[i][0], positions[i][1], positions[v][0], positions[v][1]);

                    // If it's weighted, draw label
                    if (graph instanceof WeightedGraph) {
                        double weight = ((WeightedGraph<?>) graph).getWeight(i, v);
                        if (weight != Double.MAX_VALUE) {
                            drawWeightLabel(positions[i][0], positions[i][1], positions[v][0], positions[v][1], weight);
                        }
                    }
                }
            }
        }
    }
    
    // Enhanced method for weighted graphs with distributed layout
    private void displayWeightedGraph(WeightedGraph<? extends Displayable> graph) {
        if (graph.getSize() == 0) {
            return;
        }
        
        List<? extends Displayable> vertices = graph.getVertices();
        
        // Calculate distributed positions for vertices
        double[][] positions = calculateDistributedPositions(graph.getSize());
        
        // Draw vertices at calculated positions
        for (int i = 0; i < graph.getSize(); i++) {
            drawVertex(vertices.get(i).getName(), positions[i][0], positions[i][1], i);
        }
        
        // Draw edges with weights
        for (int i = 0; i < graph.getSize(); i++) {
            java.util.List<Integer> neighbors = graph.getNeighbors(i);
            
            for (int v : neighbors) {
                // Only draw edge once (avoid duplicate edges)
                if (i < v) {
                    drawEdge(positions[i][0], positions[i][1], positions[v][0], positions[v][1]);
                    
                    // Add weight label(distance)
                    double weight = graph.getWeight(i, v);
                    if (weight != Double.MAX_VALUE) {
                        drawWeightLabel(positions[i][0], positions[i][1], positions[v][0], positions[v][1], weight);
                    }
                }
            }
        }
    }

    // Calculate distributed positions for vertices (like geographical network)
    private double[][] calculateDistributedPositions(int vertexCount) {
        // Return cached positions if available and vertex count hasn't changed
        if (cachedPositions != null && cachedVertexCount == vertexCount) {
            return cachedPositions;
        }
        
        double[][] positions = new double[vertexCount][2];
        
        if (vertexCount == 0) {
            cachedPositions = positions;
            cachedVertexCount = vertexCount;
            return positions;
        }
        
        // For small graphs, use a simple grid layout
        if (vertexCount <= 4) {
            positions = calculateGridLayout(vertexCount);
        } else {
            // For larger graphs, use a more distributed approach
            positions = calculateDistributedLayout(vertexCount);
        }
        
        // Cache the positions
        cachedPositions = positions;
        cachedVertexCount = vertexCount;
        
        return positions;
    }
    
    // Simple grid layout for small graphs
    private double[][] calculateGridLayout(int vertexCount) {
        double[][] positions = new double[vertexCount][2];
        double spacing = 150;
        double startX = margin + 100;
        double startY = margin + 100;
        
        for (int i = 0; i < vertexCount; i++) {
            if (vertexCount == 1) {
                positions[i][0] = canvasWidth / 2;
                positions[i][1] = canvasHeight / 2;
            } else if (vertexCount == 2) {
                positions[i][0] = startX + i * spacing;
                positions[i][1] = canvasHeight / 2;
            } else if (vertexCount == 3) {
                if (i == 0) {
                    positions[i][0] = canvasWidth / 2;
                    positions[i][1] = margin + 100;
                } else {
                    positions[i][0] = startX + (i - 1) * spacing;
                    positions[i][1] = canvasHeight / 2;
                }
            } else { // 4 vertices
                positions[i][0] = startX + (i % 2) * spacing;
                positions[i][1] = startY + (i / 2) * spacing;
            }
        }
        return positions;
    }
    
    // Clean organized layout for larger graphs with improved spacing
    private double[][] calculateDistributedLayout(int vertexCount) {
        double[][] positions = new double[vertexCount][2];
        
        double availableWidth = canvasWidth - 2 * margin;
        double availableHeight = canvasHeight - 2 * margin;
        
        // Calculate optimal grid dimensions
        int cols = (int) Math.ceil(Math.sqrt(vertexCount));
        int rows = (int) Math.ceil((double) vertexCount / cols);
        
        // Calculate spacing with better minimum distance for clear labels
        double minHorizontalSpacing = 120; // Increased minimum horizontal spacing
        double minVerticalSpacing = 100;  // Minimum vertical spacing
        double horizontalSpacing = Math.max(minHorizontalSpacing, availableWidth / (cols + 1));
        double verticalSpacing = Math.max(minVerticalSpacing, availableHeight / (rows + 1));
        
        // Position nodes in a clean grid pattern with better spacing
        for (int i = 0; i < vertexCount; i++) {
            int row = i / cols;
            int col = i % cols;
            
            // Center the grid if last row is incomplete
            double xOffset = 0;
            if (row == rows - 1 && vertexCount % cols != 0) {
                int nodesInLastRow = vertexCount % cols;
                xOffset = (cols - nodesInLastRow) * horizontalSpacing / 2;
            }
            
            // Apply consistent spacing
            positions[i][0] = margin + (col + 1) * horizontalSpacing + xOffset;
            positions[i][1] = margin + (row + 1) * verticalSpacing;
        }
        
        return positions;
    }

    // Move drawing vertex to a function with cleaner labels
    private void drawVertex(String name, double x, double y, int index) {
        Circle circle = new Circle(x, y, 22);
        circle.setFill(Color.LIGHTBLUE);
        circle.setStroke(Color.BLACK);
        circle.setStrokeWidth(2);

        // Create cleaner label - just the name, with index as a small number
        Text nameText = new Text(x - 15, y + 5, name);
        nameText.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        
        // Add small index number below the circle
        Text indexText = new Text(x - 5, y + 40, String.valueOf(index));
        indexText.setStyle("-fx-font-size: 10px; -fx-fill: gray;");

        getChildren().addAll(circle, nameText, indexText);
    }

    // Draw edge connecting to the edge of vertices, not their centers
    private void drawEdge(double x1, double y1, double x2, double y2) {
        try {
            // Calculate the points on the circle edges where the line should connect
            double[] edgePoints1 = getCircleEdgePoint(x1, y1, x2, y2, 22);
            double[] edgePoints2 = getCircleEdgePoint(x2, y2, x1, y1, 22);
            
            // Validate edge points
            if (edgePoints1 != null && edgePoints2 != null && 
                edgePoints1.length == 2 && edgePoints2.length == 2) {
                
                // Check if we need curved routing to avoid overlaps
                if (shouldUseCurvedRouting(x1, y1, x2, y2)) {
                    drawCurvedEdge(edgePoints1[0], edgePoints1[1], edgePoints2[0], edgePoints2[1]);
                } else {
                    Line line = new Line(edgePoints1[0], edgePoints1[1], edgePoints2[0], edgePoints2[1]);
                    line.setStroke(Color.DARKGRAY);
                    line.setStrokeWidth(2);
                    getChildren().add(line);
                }
            }
        } catch (Exception e) {
            // Fallback to simple line if edge calculation fails
            Line line = new Line(x1, y1, x2, y2);
            line.setStroke(Color.DARKGRAY);
            line.setStrokeWidth(2);
            getChildren().add(line);
        }
    }
    
    // Check if curved routing is needed to avoid overlapping edges
    private boolean shouldUseCurvedRouting(double x1, double y1, double x2, double y2) {
        // For now, use curved routing for edges that are very close horizontally
        // This will help with PNG_LOG1 and PNG_LOG2 to PNG connections
        double horizontalDistance = Math.abs(x1 - x2);
        double verticalDistance = Math.abs(y1 - y2);
        
        // Use curved routing if horizontal distance is small but vertical distance is significant
        return horizontalDistance < 50 && verticalDistance > 30;
    }
    
    // Draw a curved edge to avoid overlapping with other edges
    private void drawCurvedEdge(double x1, double y1, double x2, double y2) {
        // Calculate control points for a curved path
        double midX = (x1 + x2) / 2.0;
        double midY = (y1 + y2) / 2.0;
        
        // Determine curve direction based on which side has more space
        double curveOffset = 30; // How much to curve
        
        // Calculate perpendicular direction for the curve
        double dx = x2 - x1;
        double dy = y2 - y1;
        double length = Math.sqrt(dx * dx + dy * dy);
        
        if (length > 0) {
            // Offset perpendicular to the edge
            double offsetX = -dy / length * curveOffset;
            double offsetY = dx / length * curveOffset;
            
            // Create control points for the curve
            double controlX = midX + offsetX;
            double controlY = midY + offsetY;
            
            // Create a quadratic curve using Path
            Path curve = new Path();
            curve.getElements().add(new MoveTo(x1, y1));
            curve.getElements().add(new QuadCurveTo(controlX, controlY, x2, y2));
            
            curve.setStroke(Color.DARKGRAY);
            curve.setStrokeWidth(2);
            curve.setFill(null); // No fill, just stroke
            
            getChildren().add(curve);
        } else {
            // Fallback to straight line if calculation fails
            Line line = new Line(x1, y1, x2, y2);
            line.setStroke(Color.DARKGRAY);
            line.setStrokeWidth(2);
            getChildren().add(line);
        }
    }
    
    // Calculate the point on a circle's edge where a line should connect
    private double[] getCircleEdgePoint(double centerX, double centerY, double targetX, double targetY, double radius) {
        // Calculate direction vector from center to target
        double dx = targetX - centerX;
        double dy = targetY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // Safety check for very close or identical nodes
        if (distance < radius * 0.1) {
            // If nodes are too close, offset slightly to avoid overlap
            double offsetX = radius * 0.5;
            double offsetY = radius * 0.5;
            return new double[]{centerX + offsetX, centerY + offsetY};
        }
        
        // Normalize the direction vector and scale by radius
        double normalizedX = dx / distance;
        double normalizedY = dy / distance;
        
        return new double[]{
            centerX + normalizedX * radius,
            centerY + normalizedY * radius
        };
    }

    /** Draw weight label at midpoint of an edge with better positioning */
    private void drawWeightLabel(double x1, double y1, double x2, double y2, double weight) {
        try {
            // Calculate the actual edge points (on circle edges)
            double[] edgePoints1 = getCircleEdgePoint(x1, y1, x2, y2, 22);
            double[] edgePoints2 = getCircleEdgePoint(x2, y2, x1, y1, 22);
            
            if (edgePoints1 != null && edgePoints2 != null && 
                edgePoints1.length == 2 && edgePoints2.length == 2) {
                
                // Calculate midpoint of the actual edge line
                double midX = (edgePoints1[0] + edgePoints2[0]) / 2.0;
                double midY = (edgePoints1[1] + edgePoints2[1]) / 2.0;
                
                // Offset the label slightly to avoid overlapping with nodes
                double dx = edgePoints2[0] - edgePoints1[0];
                double dy = edgePoints2[1] - edgePoints1[1];
                double length = Math.sqrt(dx * dx + dy * dy);
                
                // For curved edges, position label at the curve's peak
                if (shouldUseCurvedRouting(x1, y1, x2, y2)) {
                    // Position label at the curve's control point
                    double curveOffset = 30;
                    if (length > 0) {
                        double offsetX = -dy / length * curveOffset;
                        double offsetY = dx / length * curveOffset;
                        midX += offsetX;
                        midY += offsetY;
                    }
                } else {
                    // Safety check for very short edges
                    if (length < 50) {
                        // For very short edges, position label above the midpoint
                        midY -= 25;
                    } else if (length > 0) {
                        // Offset perpendicular to the edge with better spacing
                        double offsetX = -dy / length * 20;
                        double offsetY = dx / length * 20;
                        
                        midX += offsetX;
                        midY += offsetY;
                    }
                }
                
                Text weightText = new Text(midX, midY, String.format("%.1f km", weight));
                weightText.setStyle("-fx-font-size: 10px; -fx-fill: red; -fx-font-weight: bold;");
                getChildren().add(weightText);
            }
        } catch (Exception e) {
            // Fallback to simple midpoint positioning
            double midX = (x1 + x2) / 2.0;
            double midY = (y1 + y2) / 2.0 - 15;
            
            Text weightText = new Text(midX, midY, String.format("%.1f km", weight));
            weightText.setStyle("-fx-font-size: 10px; -fx-fill: red; -fx-font-weight: bold;");
            getChildren().add(weightText);
        }
    }

    // Method to highlight traversal path with distributed layout
    public void highlightTraversal(List<Integer> path, Graph<? extends Displayable> graph) {
        if (path == null || path.isEmpty()) {
            return;
        }
        
        // Calculate positions using the same algorithm as the main display
        double[][] positions = calculateDistributedPositions(graph.getSize());
        
        // Highlight vertices in the path
        for (int i = 0; i < path.size(); i++) {
            int vertexIndex = path.get(i);
            double x = positions[vertexIndex][0];
            double y = positions[vertexIndex][1];
            
            Circle highlightCircle = new Circle(x, y, 25);
            highlightCircle.setFill(Color.YELLOW);
            highlightCircle.setStroke(Color.ORANGE);
            highlightCircle.setStrokeWidth(3);
            highlightCircle.setOpacity(0.7);
            
            getChildren().add(highlightCircle);
        }
        
        // Highlight edges in the path
        for (int i = 0; i < path.size() - 1; i++) {
            int from = path.get(i);
            int to = path.get(i + 1);
            
            // Calculate edge points on circle boundaries
            double[] edgePoints1 = getCircleEdgePoint(positions[from][0], positions[from][1], 
                                                    positions[to][0], positions[to][1], 20);
            double[] edgePoints2 = getCircleEdgePoint(positions[to][0], positions[to][1], 
                                                    positions[from][0], positions[from][1], 20);
            
            Line highlightLine = new Line(edgePoints1[0], edgePoints1[1], edgePoints2[0], edgePoints2[1]);
            highlightLine.setStroke(Color.ORANGE);
            highlightLine.setStrokeWidth(4);
            getChildren().add(highlightLine);
        }
    }
}
