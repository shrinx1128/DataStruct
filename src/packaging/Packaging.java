/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package packaging;

import java.io.File;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import javafx.geometry.Insets;
import javafx.scene.control.MenuBar;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Packaging extends Application {
    
    private WeightedGraph<Hub> graph; // main graph data structure(data storage)
    private GraphView graphView; // use for visual component
    
    public Packaging() {
        graph = new WeightedGraph<>();
    }
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Graph Network Management System");
        
        // Create menu buttons 
        Button addHubBtn = new Button("Add Hub");
        Button addRouteBtn = new Button("Add Bidirectional Route");
        Button showTraversalBtn = new Button("Show Traversal Graph Network");
        Button removeHubBtn = new Button("Remove Hub");
        Button removeRouteBtn = new Button("Remove Route");
        Button exitBtn = new Button("Exit");
        
        
        BorderPane root = new BorderPane();
        Supplier<WeightedGraph<Hub>> graphSupplier = () -> this.graph;
        
        Consumer<WeightedGraph<Hub>> graphReplacer = (loadedGraph) -> {
            this.graph = loadedGraph;
            showAlert("Success", "Graph loaded successfully!\n\nPlease open or refresh the 'Traversal Graph' window to see the changes.");
        };
        
        MenuBar menuBar = GraphSaveLoadMenu.build(primaryStage, root, graphSupplier, graphReplacer);
        root.setTop(menuBar);
        
        // Create menu bar for save and load graph
        addHubBtn.setOnAction(e -> showAddHubDialog());
        removeHubBtn.setOnAction(e -> showRemoveHubDialog());
        removeRouteBtn.setOnAction(e -> showRemoveRouteDialog());
        addRouteBtn.setOnAction(e -> showAddRouteDialog());
        showTraversalBtn.setOnAction(e -> showTraversalGraph());
        exitBtn.setOnAction(e -> {
            Platform.exit();
            System.exit(0);
        });
        
        VBox menuBox = new VBox(10);
        menuBox.setPadding(new Insets(20));
        menuBox.getChildren().addAll(
            new Label("Graph Network Management System"),
            addHubBtn, 
            addRouteBtn,
            removeHubBtn,
            removeRouteBtn,
            showTraversalBtn,
            exitBtn
        );
        root.setCenter(menuBox);
        
        Scene scene = new Scene(root, 400, 350);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    
    private void showAddHubDialog() {
        Stage dialog = new Stage(); // create a new window 
        dialog.setTitle("Add Hub");
        
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);
        
        TextField nameField = new TextField();
        
        grid.add(new Label("Hub Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        
        Button addBtn = new Button("Add Hub");
        Button cancelBtn = new Button("Cancel");
        
        addBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (!name.isEmpty()) {
                Hub hub = new Hub(name);
                if (graph.addVertex(hub)) { //add nodes 
                    showAlert("Success", "Hub added successfully!");
                } else { // error message 
                    showAlert("Error", "Hub already exists!");
                }
                dialog.close();
            } else { // error message
                showAlert("Error", "Hub name cannot be empty!");
            }
        });
        
        cancelBtn.setOnAction(e -> dialog.close());
        
        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addBtn, cancelBtn);
        grid.add(buttonBox, 1, 1);
        
        Scene dialogScene = new Scene(grid, 300, 150);
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }

    private void showRemoveHubDialog() {
        if (graph.getSize() == 0) {
            showAlert("Error", "No hubs to remove!");
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle("Remove Hub");

        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        ComboBox<String> hubCombo = new ComboBox<>();
        for (Hub hub : graph.getVertices()) {
            hubCombo.getItems().add(hub.getName());
        }

        Button removeBtn = new Button("Remove");
        Button cancelBtn = new Button("Cancel");

        removeBtn.setOnAction(e -> {
            String hubName = hubCombo.getValue();
            if (hubName == null) {
                showAlert("Error", "Please select a hub!");
                return;
            }
            boolean removed = graph.removeVertex(new Hub(hubName));
            if (removed) {
                showAlert("Success", "Hub removed successfully!");
            } else {
                showAlert("Error", "Hub could not be removed!");
            }
            dialog.close();
        });

        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttonBox = new HBox(10, removeBtn, cancelBtn);
        box.getChildren().addAll(new Label("Select Hub to Remove:"), hubCombo, buttonBox);

        dialog.setScene(new Scene(box, 300, 150));
        dialog.showAndWait();
    }


    private void showAddRouteDialog() {
        if (graph.getSize() < 2) {
            showAlert("Error", "Need at least 2 hubs to add a route!");
            return;
        }
        
        Stage dialog = new Stage();
        dialog.setTitle("Add Bidirectional Route");
        
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);
        
        ComboBox<String> fromCombo = new ComboBox<>();
        ComboBox<String> toCombo = new ComboBox<>();
        TextField distanceField = new TextField();
        
        // Dropdown list with hub names
        List<Hub> vertices = graph.getVertices();
        for (Hub hub : vertices) {
            fromCombo.getItems().add(hub.getName());
            toCombo.getItems().add(hub.getName());
        }
        
        grid.add(new Label("Hub A:"), 0, 0);
        grid.add(fromCombo, 1, 0);
        grid.add(new Label("Hub B:"), 0, 1);
        grid.add(toCombo, 1, 1);
        grid.add(new Label("Distance (km):"), 0, 2);
        grid.add(distanceField, 1, 2);
        
        // mention this is bidirectional 
        Label infoLabel = new Label("This is two-way connection between the selected hubs(bidirectional)");
        infoLabel.setStyle("-fx-text-fill: blue; -fx-font-style: italic;");
        grid.add(infoLabel, 0, 3, 2, 1);
        
        Button addBtn = new Button("Add Edges");
        Button cancelBtn = new Button("Cancel");
        
        addBtn.setOnAction(e -> {
            try {
                String fromName = fromCombo.getValue();
                String toName = toCombo.getValue();
                double distance = Double.parseDouble(distanceField.getText());
                
                if (fromName == null || toName == null) {
                    showAlert("Error", "Please select both hubs!");
                    return;
                }
                
                if (fromName.equals(toName)) {
                    showAlert("Error", "Cannot connect hub to itself!");
                    return;
                }
                
                int fromIndex = graph.getIndex(new Hub(fromName));
                int toIndex = graph.getIndex(new Hub(toName));
                
                if (graph.addEdge(fromIndex, toIndex, distance)) {
                    showAlert("Success", "Edge added successfully!\n");
                } else {
                    showAlert("Error", "Edge already exists!");
                }
                dialog.close();
            } catch (NumberFormatException ex) {
                showAlert("Error", "Please enter valid distance!");
            }
        });
        
        cancelBtn.setOnAction(e -> dialog.close());
        
        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(addBtn, cancelBtn);
        grid.add(buttonBox, 1, 4);
        
        Scene dialogScene = new Scene(grid, 350, 250);
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }

    private void showRemoveRouteDialog() {
        if (graph.getSize() < 2) {
            showAlert("Error", "Not enough hubs to remove a route!");
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle("Remove Route");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        ComboBox<String> fromCombo = new ComboBox<>();
        ComboBox<String> toCombo = new ComboBox<>();
        for (Hub hub : graph.getVertices()) {
            fromCombo.getItems().add(hub.getName());
            toCombo.getItems().add(hub.getName());
        }

        grid.add(new Label("Hub A:"), 0, 0);
        grid.add(fromCombo, 1, 0);
        grid.add(new Label("Hub B:"), 0, 1);
        grid.add(toCombo, 1, 1);

        Button removeBtn = new Button("Remove");
        Button cancelBtn = new Button("Cancel");

        removeBtn.setOnAction(e -> {
            String fromName = fromCombo.getValue();
            String toName = toCombo.getValue();

            if (fromName == null || toName == null) {
                showAlert("Error", "Please select both hubs!");
                return;
            }
            if (fromName.equals(toName)) {
                showAlert("Error", "Cannot remove a route from a hub to itself!");
                return;
            }

            int fromIndex = graph.getIndex(new Hub(fromName));
            int toIndex = graph.getIndex(new Hub(toName));

            boolean removed1 = graph.removeEdge(fromIndex, toIndex);
            boolean removed2 = graph.removeEdge(toIndex, fromIndex);

            if (removed1 && removed2) {
                showAlert("Success", "Route removed successfully!");
            } else {
                showAlert("Error", "Route does not exist!");
            }
            dialog.close();
        });

        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttonBox = new HBox(10, removeBtn, cancelBtn);
        grid.add(buttonBox, 1, 2);

        dialog.setScene(new Scene(grid, 350, 200));
        dialog.showAndWait();
    }


    private void showTraversalGraph() {
        if (graph.getSize() == 0) {
            showAlert("Error", "No hubs in the graph!");
            return;
        }
        
        Stage graphStage = new Stage();
        graphStage.setTitle("Graph Network Visualization");
        
        BorderPane borderPane = new BorderPane();
        
        // Create graph view
        graphView = new GraphView(graph);
        borderPane.setCenter(graphView);
        
        // Create control panel
        VBox controlPanel = new VBox(10);
        controlPanel.setPadding(new Insets(10));
        
        ComboBox<String> startCombo = new ComboBox<>();
        ComboBox<String> endCombo = new ComboBox<>();
        List<Hub> vertices = graph.getVertices();
        for (Hub hub : vertices) {
            startCombo.getItems().add(hub.getName());
            endCombo.getItems().add(hub.getName());
        }
        
        Button dfsBtn = new Button("DFS Traversal");
        Button ucsBtn = new Button("UCS (Uniform Cost Search)");
        Button refreshBtn = new Button("Refresh Graph");
        Button editHubBtn = new Button("Edit Hub Name");
        Button editRouteBtn = new Button("Edit Route Distance");
        
        editHubBtn.setOnAction(e -> showEditHubDialog(startCombo, endCombo));
        editRouteBtn.setOnAction(e -> showEditRouteDialog());
        
        //DFS
        dfsBtn.setOnAction(e -> {
            if (startCombo.getValue() != null && endCombo.getValue() != null) {
                int startIndex = graph.getIndex(new Hub(startCombo.getValue()));
                int endIndex = graph.getIndex(new Hub(endCombo.getValue()));
                AbstractGraph<Hub>.Tree tree = graph.dfsToTarget(startIndex, endIndex);
                showTraversalResult("DFS to Target", tree, startCombo.getValue(), endCombo.getValue());
                
                // Highlight the traversal path
                graphView.getChildren().clear();
                graphView = new GraphView(graph);
                graphView.highlightTraversal(tree.getSearchOrder(), graph);
                borderPane.setCenter(graphView);
            } else {
                showAlert("Error", "Please select both start and end hubs!");
            }
        });
        
        //UCS
        ucsBtn.setOnAction(e -> {
            if (startCombo.getValue() != null && endCombo.getValue() != null) {
                int startIndex = graph.getIndex(new Hub(startCombo.getValue()));
                int endIndex = graph.getIndex(new Hub(endCombo.getValue()));
                AbstractGraph<Hub>.Tree tree = graph.findShortestDistancePath(startIndex, endIndex);
                showTraversalResult("UCS (Uniform Cost Search)", tree, startCombo.getValue(), endCombo.getValue());
                
                // Highlight the traversal path
                graphView.getChildren().clear();
                graphView = new GraphView(graph);
                graphView.highlightTraversal(tree.getSearchOrder(), graph);
                borderPane.setCenter(graphView);
            } else {
                showAlert("Error", "Please select both start and end hubs!");
            }
        });
        
        refreshBtn.setOnAction(e -> {
            // Refresh the graph view
            graphView.getChildren().clear();
            graphView = new GraphView(graph);
            borderPane.setCenter(graphView);
            
            // Also refresh the ComboBox items
            refreshComboBoxItems(startCombo, endCombo);
        });
        
        controlPanel.getChildren().addAll(
            new Label("Select Starting Hub:"),
            startCombo,
            new Label("Select Ending Hub:"),
            endCombo,
            dfsBtn,
            ucsBtn,
            editHubBtn,
            editRouteBtn,
            refreshBtn
        );
        
        borderPane.setRight(controlPanel);
        
            Scene scene = new Scene(borderPane, 1400, 1000);
        graphStage.setScene(scene);
        graphStage.show();
    }
    
    // Helper method to refresh ComboBox items after vertex name changes
    private void refreshComboBoxItems(ComboBox<String> startCombo, ComboBox<String> endCombo) {
        // Clear existing items
        startCombo.getItems().clear();
        endCombo.getItems().clear();
        
        // Add updated vertex names
        List<Hub> vertices = graph.getVertices();
        for (Hub hub : vertices) {
            startCombo.getItems().add(hub.getName());
            endCombo.getItems().add(hub.getName());
        }
    }
    
    private void showEditHubDialog(ComboBox<String> startCombo, ComboBox<String> endCombo) {
        if (graph.getSize() == 0) {
            showAlert("Error", "No hubs to edit!");
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle("Edit Hub Name");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        ComboBox<String> hubCombo = new ComboBox<>();
        for (Hub hub : graph.getVertices()) {
            hubCombo.getItems().add(hub.getName());
        }

        TextField newNameField = new TextField();
        newNameField.setPromptText("Enter new name");

        grid.add(new Label("Select Hub to Rename:"), 0, 0);
        grid.add(hubCombo, 1, 0);
        grid.add(new Label("New Hub Name:"), 0, 1);
        grid.add(newNameField, 1, 1);

        Button saveBtn = new Button("Save Changes");
        saveBtn.setOnAction(e -> {
            String oldName = hubCombo.getValue();
            String newName = newNameField.getText().trim();

            if (oldName == null) {
                showAlert("Error", "Please select a hub to rename!");
                return;
            }
            if (newName.isEmpty()) {
                showAlert("Error", "New name cannot be empty!");
                return;
            }
            if (graph.getIndex(new Hub(newName)) != -1) {
                showAlert("Error", "A hub with this name already exists!");
                return;
            }

            int index = graph.getIndex(new Hub(oldName));
            if (index != -1) {
                Hub hubToRename = graph.getVertex(index);
                hubToRename.setName(newName);
                
                // Update the ComboBox items in the traversal window
                refreshComboBoxItems(startCombo, endCombo);
                
                showAlert("Success", "Hub renamed successfully!");
            }
            dialog.close();
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttonBox = new HBox(10, saveBtn, cancelBtn);
        grid.add(buttonBox, 1, 2);

        dialog.setScene(new Scene(grid, 400, 200));
        dialog.showAndWait();
    }

        private void showEditRouteDialog() {
        if (graph.getSize() < 2) {
            showAlert("Error", "Not enough hubs to have a route to edit!");
            return;
        }

        Stage dialog = new Stage();
        dialog.setTitle("Edit Route Distance");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(10);
        grid.setHgap(10);

        ComboBox<String> hubACombo = new ComboBox<>();
        ComboBox<String> hubBCombo = new ComboBox<>();
        for (Hub hub : graph.getVertices()) {
            hubACombo.getItems().add(hub.getName());
            hubBCombo.getItems().add(hub.getName());
        }

        TextField newDistanceField = new TextField();
        newDistanceField.setPromptText("Enter new distance (km)");

        grid.add(new Label("Hub A:"), 0, 0);
        grid.add(hubACombo, 1, 0);
        grid.add(new Label("Hub B:"), 0, 1);
        grid.add(hubBCombo, 1, 1);
        grid.add(new Label("New Distance:"), 0, 2);
        grid.add(newDistanceField, 1, 2);

        Button saveBtn = new Button("Save Changes");
        saveBtn.setOnAction(e -> {
            String hubAName = hubACombo.getValue();
            String hubBName = hubBCombo.getValue();

            if (hubAName == null || hubBName == null) {
                showAlert("Error", "Please select both hubs of the route!");
                return;
            }
            if (hubAName.equals(hubBName)) {
                showAlert("Error", "Hubs cannot be the same!");
                return;
            }

            try {
                double newDistance = Double.parseDouble(newDistanceField.getText());
                if (newDistance <= 0) {
                    showAlert("Error", "Distance must be a positive number.");
                    return;
                }

                int indexA = graph.getIndex(new Hub(hubAName));
                int indexB = graph.getIndex(new Hub(hubBName));

                if (graph.setWeight(indexA, indexB, newDistance)) {
                    showAlert("Success", "Route distance updated successfully!");
                    dialog.close();
                } else {
                    showAlert("Error", "This route does not exist. Please add it first.");
                }

            } catch (NumberFormatException ex) {
                showAlert("Error", "Please enter a valid number for the distance.");
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());

        HBox buttonBox = new HBox(10, saveBtn, cancelBtn);
        grid.add(buttonBox, 1, 3);

        dialog.setScene(new Scene(grid, 400, 250));
        dialog.showAndWait();
    }
    
    private void showTraversalResult(String title, AbstractGraph<Hub>.Tree tree, String startHub, String endHub) {
        Stage resultStage = new Stage();
        resultStage.setTitle(title);
        
        VBox resultBox = new VBox(10);
        resultBox.setPadding(new Insets(20));
        
        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefRowCount(15);
        resultArea.setPrefColumnCount(50);
        
        StringBuilder sb = new StringBuilder();
        sb.append(title).append(" Results:\n\n");
        sb.append("Start Hub: ").append(startHub).append("\n");
        sb.append("End Hub: ").append(endHub).append("\n");
        sb.append("Search Order: ");
        
        List<Integer> searchOrder = tree.getSearchOrder();
        for (int i = 0; i < searchOrder.size(); i++) {
            Hub hub = graph.getVertex(searchOrder.get(i));
            sb.append(hub.getName());
            if (i < searchOrder.size() - 1) {
                sb.append(" -> ");
            }
        }
        sb.append("\n\nNumber of vertices found: ").append(tree.getNumberOfVerticesFound());
        
        // Check if end hub was reached
        boolean endHubReached = false;
        for (int i = 0; i < searchOrder.size(); i++) {
            Hub hub = graph.getVertex(searchOrder.get(i));
            if (hub.getName().equals(endHub)) {
                endHubReached = true;
                sb.append("\nEnd hub reached at position: ").append(i + 1);
                break;
            }
        }
        
        if (!endHubReached) {
            sb.append("\nEnd hub was not reached in this traversal.");
        } else {
            // Show the path from start to end
            sb.append("\n\nPath from ").append(startHub).append(" to ").append(endHub).append(":");
            List<Hub> path = tree.getPath(graph.getIndex(new Hub(endHub)));
            for (int i = path.size() - 1; i >= 0; i--) {
                sb.append(" ").append(path.get(i).getName());
                if (i > 0) {
                    sb.append(" ->");
                }
            }
            
            // Calculate and display total weight for UCS
            if (title.contains("UCS") || title.contains("Uniform Cost Search")) {
                double totalWeight = calculatePathWeight(path);
                sb.append("\n\nTotal Distance: ").append(String.format("%.1f", totalWeight)).append(" km");
            }
        }
        
        resultArea.setText(sb.toString());
        resultBox.getChildren().add(resultArea);
        
        Scene scene = new Scene(resultBox, 500, 400);
        resultStage.setScene(scene);
        resultStage.show();
    }
    
    // Helper method to calculate total weight of a path
    private double calculatePathWeight(List<Hub> path) {
        double totalWeight = 0.0;
        
        for (int i = 0; i < path.size() - 1; i++) {
            int fromIndex = graph.getIndex(path.get(i));
            int toIndex = graph.getIndex(path.get(i + 1));
            totalWeight += graph.getWeight(fromIndex, toIndex);
        }
        
        return totalWeight;
    }
    
    // result window 
    private void showAllPathsResult(String startHub, String endHub) {
        Stage resultStage = new Stage(); // create a new window to show the result
        resultStage.setTitle("All Possible Paths");
        
        VBox resultBox = new VBox(10);
        resultBox.setPadding(new Insets(20));
        
        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefRowCount(20);
        resultArea.setPrefColumnCount(60);
        
        StringBuilder sb = new StringBuilder();
        sb.append("All Possible Paths Results:\n\n");
        sb.append("Start Hub: ").append(startHub).append("\n");
        sb.append("End Hub: ").append(endHub).append("\n\n");
        
        int startIndex = graph.getIndex(new Hub(startHub));
        int endIndex = graph.getIndex(new Hub(endHub));
        List<List<Integer>> allPaths = graph.findAllPaths(startIndex, endIndex);
        
        if (allPaths.isEmpty()) {
            sb.append("No paths found between ").append(startHub).append(" and ").append(endHub).append(".");
        } else {
            sb.append("Found ").append(allPaths.size()).append(" path(s):\n\n");
            
            for (int i = 0; i < allPaths.size(); i++) {
                List<Integer> path = allPaths.get(i);
                sb.append("Path ").append(i + 1).append(" (").append(path.size() - 1).append(" hops): ");
                
                for (int j = 0; j < path.size(); j++) {
                    Hub hub = graph.getVertex(path.get(j));
                    sb.append(hub.getName());
                    if (j < path.size() - 1) {
                        sb.append(" -> ");
                    }
                }
                sb.append("\n");
                
                // calculate total distance existing path
                double totalDistance = 0;
                for (int j = 0; j < path.size() - 1; j++) {
                    totalDistance += graph.getWeight(path.get(j), path.get(j + 1));
                }
                sb.append("Total Distance: ").append(String.format("%.1f", totalDistance)).append(" km\n\n");
            }
            
            // find shortest path by hops
            List<Integer> shortestByHops = allPaths.get(0);
            for (List<Integer> path : allPaths) {
                if (path.size() < shortestByHops.size()) {
                    shortestByHops = path;
                }
            }
            
            // find shortest path by distance
            List<Integer> shortestByDistance = allPaths.get(0);
            double minDistance = Double.MAX_VALUE;
            for (List<Integer> path : allPaths) {
                double totalDistance = 0;
                for (int j = 0; j < path.size() - 1; j++) {
                    totalDistance += graph.getWeight(path.get(j), path.get(j + 1));
                }
                if (totalDistance < minDistance) {
                    minDistance = totalDistance;
                    shortestByDistance = path;
                }
            }
            
            sb.append("Shortest path by hops: ");
            for (int j = 0; j < shortestByHops.size(); j++) {
                Hub hub = graph.getVertex(shortestByHops.get(j));
                sb.append(hub.getName());
                if (j < shortestByHops.size() - 1) {
                    sb.append(" -> ");
                }
            }
            sb.append(" (").append(shortestByHops.size() - 1).append(" hops)\n");
            
            sb.append("Shortest path by distance: ");
            for (int j = 0; j < shortestByDistance.size(); j++) {
                Hub hub = graph.getVertex(shortestByDistance.get(j));
                sb.append(hub.getName());
                if (j < shortestByDistance.size() - 1) {
                    sb.append(" -> ");
                }
            }
            double totalDistance = 0;
            for (int j = 0; j < shortestByDistance.size() - 1; j++) {
                totalDistance += graph.getWeight(shortestByDistance.get(j), shortestByDistance.get(j + 1));
            }
            sb.append(" (").append(String.format("%.1f", totalDistance)).append(" km)\n");
        }
        
        resultArea.setText(sb.toString());
        resultBox.getChildren().add(resultArea);
        
        Scene scene = new Scene(resultBox, 600, 500);
        resultStage.setScene(scene);
        resultStage.show();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
