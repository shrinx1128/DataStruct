# Graph Network Management System

A Java application for managing a network of hubs with weighted edges (distances) and performing graph traversals.

## Features

1. **Add Hub** - Add network hubs by name only
2. **Add Route** - Connect hubs with weighted edges (distance in km)
3. **Show Traversal Graph Network** - Perform BFS and DFS traversals
4. **Exit** - Close the application

## Classes Overview

### Core Classes

- **`Graph<V>`** - Interface defining graph operations
- **`AbstractGraph<V>`** - Abstract implementation with BFS and DFS algorithms
- **`WeightedGraph<V>`** - Extends AbstractGraph to support weighted edges
- **`Hub`** - Represents a network hub with name only
- **`Displayable`** - Interface for vertices that can be displayed

### Application Classes

- **`GraphNetworkApp`** - Console-based application with menu system
- **`TestGraphNetwork`** - Demo program with sample data
- **`Packaging`** - JavaFX-based GUI application (requires JavaFX)

## How to Run

### Console Version (Recommended)
```bash
javac -d bin src/packaging/*.java
java -cp bin packaging.GraphNetworkApp
```

### Test Demo
```bash
javac -d bin src/packaging/*.java
java -cp bin packaging.TestGraphNetwork
```

### GUI Version (requires JavaFX)
```bash
javac -d bin src/packaging/*.java
java -cp bin --module-path /path/to/javafx --add-modules javafx.controls,javafx.fxml packaging.Packaging
```

## Sample Usage

### Adding Hubs
1. Select "Add Hub" from the menu
2. Enter hub name (e.g., "Singapore")
3. Hub is added to the network

### Adding Routes
1. Select "Add Route" from the menu
2. Choose source hub from the list
3. Choose destination hub from the list
4. Enter distance in kilometers (e.g., 350.0)

### Performing Traversals
1. Select "Show Traversal Graph Network"
2. Choose a starting hub
3. Select BFS or DFS traversal
4. View the traversal results

## Sample Output

```
=== Graph Network Management System Demo ===

Adding hubs...
Added hub: Singapore
Added hub: Kuala Lumpur
Added hub: Bangkok
Added hub: Jakarta
Added hub: Manila

Adding routes...
Added route: Singapore -> Kuala Lumpur (350.0 km)
Added route: Singapore -> Jakarta (850.0 km)
Added route: Kuala Lumpur -> Bangkok (1200.0 km)
Added route: Kuala Lumpur -> Jakarta (1100.0 km)
Added route: Bangkok -> Manila (2200.0 km)
Added route: Jakarta -> Manila (2400.0 km)

=== Graph Structure ===
Singapore (0): (Singapore, Kuala Lumpur, 350.0km) (Singapore, Jakarta, 850.0km) 
Kuala Lumpur (1): (Kuala Lumpur, Singapore, 350.0km) (Kuala Lumpur, Bangkok, 1200.0km) (Kuala Lumpur, Jakarta, 1100.0km) 
Bangkok (2): (Bangkok, Kuala Lumpur, 1200.0km) (Bangkok, Manila, 2200.0km) 
Jakarta (3): (Jakarta, Singapore, 850.0km) (Jakarta, Kuala Lumpur, 1100.0km) (Jakarta, Manila, 2400.0km) 
Manila (4): (Manila, Bangkok, 2200.0km) (Manila, Jakarta, 2400.0km) 

=== BFS Traversal from Singapore ===
BFS Traversal Results:
Root: Singapore
Search Order: Singapore -> Kuala Lumpur -> Jakarta -> Bangkok -> Manila
Number of vertices found: 5

Tree Structure:
Root is: Singapore
Edges: (Singapore, Kuala Lumpur) (Singapore, Jakarta) (Kuala Lumpur, Bangkok) (Jakarta, Manila) 
```

## Technical Details

- **Graph Representation**: Adjacency list with weighted edges
- **Traversal Algorithms**: Breadth-First Search (BFS) and Depth-First Search (DFS)
- **Weight Support**: Distances stored in kilometers
- **Visualization**: Console-based output and optional JavaFX GUI
- **Simplified Design**: Hubs are identified by name only, no spatial coordinates required

## Requirements

- Java 8 or higher
- JavaFX (for GUI version only)
- No external dependencies

## File Structure

```
Packaging/
├── src/packaging/
│   ├── Graph.java              # Graph interface
│   ├── AbstractGraph.java      # Abstract graph implementation
│   ├── WeightedGraph.java       # Weighted graph implementation
│   ├── Hub.java               # Hub class (name only)
│   ├── Displayable.java        # Displayable interface
│   ├── GraphView.java          # JavaFX visualization
│   ├── GraphNetworkApp.java    # Console application
│   ├── TestGraphNetwork.java   # Demo program
│   └── Packaging.java          # JavaFX application
└── README.md                   # This file
```

## Changes Made

- **Removed Coordinate System**: Hubs no longer require X and Y coordinates
- **Simplified Hub Creation**: Only hub name is required when adding new hubs
- **Streamlined Interface**: Reduced input requirements for better user experience
- **Maintained Functionality**: All graph operations and traversals remain fully functional
