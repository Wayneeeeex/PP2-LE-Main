package application;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class StockManagerController {

    @FXML
    private ListView<StockManagerBackend.StockItem> listView;

    @FXML
    private TextField nameField;

    @FXML
    private TextField quantityField;

    @FXML
    private TextField priceField;

    @FXML
    private ChoiceBox<String> categoryChoiceBox;

    @FXML
    private TextArea descriptionField;

    @FXML
    private Button removeButton;

    @FXML
    private Button editButton;

    @FXML
    private Button logoutButton;
    @FXML
    private void displayAll() {
        displayAllItems(); 
    }

    private StockManagerBackend backend;
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }
    private void displayAllItems() {
        listView.getItems().clear();
        listView.getItems().addAll(backend.getStockItems());
    }

    @FXML
    public void initialize() {
        categoryChoiceBox.getItems().addAll("CPU", "RAM", "GPU", "Motherboard", "PSU", "Storage");
        init();

        listView.setCellFactory(param -> new StockItemCell());

        listView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<StockManagerBackend.StockItem>() {
            @Override
            public void changed(ObservableValue<? extends StockManagerBackend.StockItem> observable, StockManagerBackend.StockItem oldValue, StockManagerBackend.StockItem newValue) {
                updateFieldsFromSelection();
            }
        });
    }

    private void init() {
        backend = new StockManagerBackend();
        backend.loadStockItemsFromFile("C:\\Users\\compa\\OneDrive\\Documents\\stocks.csv");
        updateListView();
    }

    @FXML
    private void addStockItem() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String quantityText = quantityField.getText().trim();
        String category = categoryChoiceBox.getValue();
        String description = descriptionField.getText().trim(); 
        // Check if any field is empty
        if (name.isEmpty() || priceText.isEmpty() || quantityText.isEmpty() || category == null || description.isEmpty()) {
            showAlert(AlertType.ERROR, "Error", "Please fill all fields and select a category.");
            return;
        }
        // Check if the item already exists
        if (backend.itemExists(name, category)) {
            showAlert(AlertType.ERROR, "Error", "A stock item with the same name already exists.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);
            backend.addStockItem(name, price, quantity, category, description);
            backend.saveStockItemsToFile("C:\\Users\\compa\\OneDrive\\Documents\\stocks.csv");
            updateListView();
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Error", "Invalid Quantity or Price!!");
        }
    }

    @FXML
    private void removeStockItem() {
        int selectedIndex = listView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            backend.removeStockItem(selectedIndex);
            backend.saveStockItemsToFile("C:\\Users\\compa\\OneDrive\\Documents\\stocks.csv");
            updateListView();
        } else {
            showAlert(AlertType.WARNING, "Warning", "No item selected.");
        }
    }

    @FXML
    private void editStockItem() {
        int selectedIndex = listView.getSelectionModel().getSelectedIndex();
        if (selectedIndex >= 0) {
            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String quantityText = quantityField.getText().trim();
            String category = categoryChoiceBox.getValue();
            String description = descriptionField.getText().trim();

            if (name.isEmpty() || priceText.isEmpty() || quantityText.isEmpty() || category == null || description.isEmpty()) {
                showAlert(AlertType.ERROR, "Error", "Please fill all fields and select a category.");
                return;
            }

            if (backend.itemExists(name, category) && !backend.getStockItems().get(selectedIndex).getName().equalsIgnoreCase(name)) {
                showAlert(AlertType.ERROR, "Error", "A stock item with the same name already exists.");
                return;
            }

            try {
                double price = Double.parseDouble(priceText);
                int quantity = Integer.parseInt(quantityText);
                backend.updateStockItem(selectedIndex, name, price, quantity, category, description);
                backend.saveStockItemsToFile("C:\\Users\\compa\\OneDrive\\Documents\\stocks.csv");
                updateListView();
            } catch (NumberFormatException e) {
                showAlert(AlertType.ERROR, "Error", "Invalid Quantity or Price!!");
            }
        } else {
            showAlert(AlertType.ERROR, "Error", "No item selected to edit.");
        }
    }

    @FXML
    private void logoutManager() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Login.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Login");
            stage.show();
            Stage currentStage = (Stage) logoutButton.getScene().getWindow();
            currentStage.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void addImage() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showAlert(AlertType.ERROR, "Error", "Name is Empty!");
            return;
        }

        File imgSampleFolder = new File("C:\\Users\\compa\\OneDrive\\Pictures\\imgsample");
        if (!imgSampleFolder.exists()) {
            imgSampleFolder.mkdir();
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Image File");
        File selectedFile = fileChooser.showOpenDialog(stage);
        if (selectedFile != null) {

          
            if (backend.hasImage(name)) {
                showAlert(AlertType.WARNING, "Warning", "An image already exists for this item. Do you want to replace it?");                
            } else {
                // Construct the destination file path with name
                String destFilePath = "C:\\Users\\compa\\OneDrive\\Pictures\\imgsample" + File.separator + name + getFileExtension(selectedFile.getName());
                File destFile = new File(destFilePath);

                // Copy the selected file
                try {
                    Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    backend.addImage(name, destFile); 
                } catch (IOException e) {
                    showAlert(AlertType.ERROR, "Error", "Failed to copy image file.");
                    e.printStackTrace();
                }
            }
        }
    }
    // Helper method to extract file extension
    private String getFileExtension(String filename) {
        int lastIndex = filename.lastIndexOf('.');
        if (lastIndex == -1) {
            return ""; 
        }
        return filename.substring(lastIndex);
    }

    @FXML
    private void displayCPU() {
        displayItemsByCategory("CPU");
    }

    @FXML
    private void displayRAM() {
        displayItemsByCategory("RAM");
    }

    @FXML
    private void displayGPU() {
        displayItemsByCategory("GPU");
    }

    @FXML
    private void displayMotherboard() {
        displayItemsByCategory("Motherboard");
    }

    @FXML
    private void displayPSU() {
        displayItemsByCategory("PSU");
    }

    @FXML
    private void displayStorage() {
        displayItemsByCategory("Storage");
    }

    private void displayItemsByCategory(String category) {
        listView.getItems().clear();
        for (StockManagerBackend.StockItem item : backend.getStockItems()) {
            if (item.getCategory().equalsIgnoreCase(category)) {
                listView.getItems().add(item);
            }
        }
    }

    private void updateListView() {
        listView.getItems().clear();
        listView.getItems().addAll(backend.getStockItems());
    }

    private void updateFieldsFromSelection() {
        StockManagerBackend.StockItem selectedItem = listView.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            nameField.setText(selectedItem.getName());
            quantityField.setText(String.valueOf(selectedItem.getQuantity()));
            priceField.setText(String.valueOf(selectedItem.getPrice()));
            categoryChoiceBox.setValue(selectedItem.getCategory());
            descriptionField.setText(selectedItem.getDescription());  
        }
    }


    private void showAlert(AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
