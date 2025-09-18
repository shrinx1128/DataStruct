package packaging;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.*;
import java.io.File;
import java.nio.file.Path;
import java.util.function.Supplier;
import java.util.function.Consumer;

public final class GraphSaveLoadMenu {

    private GraphSaveLoadMenu() {}

    public static MenuBar build(Stage stage,BorderPane root, Supplier<WeightedGraph<Hub>> graphSupplier, Consumer<WeightedGraph<Hub>> graphReplacer) {

        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");

        MenuItem saveItem = new MenuItem("Save Graph...");
        saveItem.setOnAction(e -> {
            try {
                FileChooser fc = new FileChooser();
                fc.setTitle("Save Graph as .txt");
                fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
                File file = fc.showSaveDialog(stage);
                if (file != null) {
                    SaveLoadUtils.saveToFile(graphSupplier.get(), Path.of(file.getAbsolutePath()));
                    // You can replace with your own alert/toast
                    System.out.println("Saved to: " + file.getAbsolutePath());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        MenuItem openItem = new MenuItem("Open Graph...");
        openItem.setOnAction(e -> {
            try {
                FileChooser fc = new FileChooser();
                fc.setTitle("Open Graph .txt");
                fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
                File file = fc.showOpenDialog(stage);
                if (file != null) {
                    WeightedGraph<Hub> loaded = SaveLoadUtils.loadFromFile(Path.of(file.getAbsolutePath()));
                    graphReplacer.accept(loaded); // replace graph + refresh UI
                    System.out.println("Loaded from: " + file.getAbsolutePath());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        fileMenu.getItems().addAll(saveItem, openItem);
        menuBar.getMenus().add(fileMenu);
        return menuBar;
    }
}
