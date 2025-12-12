package com.hxh;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    // DATABASE CONFIGURATION
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hxh_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private ObservableList<Hunter> data;
    private TableView<Hunter> table; // Made global so buttons can access it
    private TextField nameInput;
    private TextField nenInput;

    @Override
    public void start(Stage primaryStage) {
        // --- 1. TABLE VIEW (READ) ---
        table = new TableView<>();

        TableColumn<Hunter, String> nameCol = new TableColumn<>("Hunter Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setMinWidth(200);

        TableColumn<Hunter, String> nenCol = new TableColumn<>("Nen Type");
        nenCol.setCellValueFactory(new PropertyValueFactory<>("nenType"));
        nenCol.setMinWidth(200);

        table.getColumns().addAll(nameCol, nenCol);

        // Load data from DB
        data = fetchHunters();
        table.setItems(data);

        // --- 2. INPUT FORM ---
        nameInput = new TextField();
        nameInput.setPromptText("Name (e.g. Gon)");
        
        nenInput = new TextField();
        nenInput.setPromptText("Nen (e.g. Enhancer)");

        // --- 3. CRUD BUTTONS ---
        Button addButton = new Button("Add");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");

        // Styling the buttons slightly
        addButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        updateButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");

        // --- 4. BUTTON LOGIC ---
        
        // CREATE (Add)
        addButton.setOnAction(e -> {
            if (saveToDB(nameInput.getText(), nenInput.getText())) {
                data.add(new Hunter(nameInput.getText(), nenInput.getText()));
                clearInputs();
            }
        });

        // UPDATE (Edit)
        updateButton.setOnAction(e -> {
            Hunter selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String oldName = selected.getName(); // Remember who we are editing
                String newName = nameInput.getText();
                String newNen = nenInput.getText();
                
                if (updateInDB(oldName, newName, newNen)) {
                    // Update the object in the table directly
                    selected.setName(newName);
                    selected.setNenType(newNen);
                    table.refresh(); // Refresh visual table
                    clearInputs();
                }
            } else {
                showAlert("Select a Hunter", "Please click on a row to update.");
            }
        });

        // DELETE (Remove)
        deleteButton.setOnAction(e -> {
            Hunter selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (deleteFromDB(selected.getName())) {
                    data.remove(selected);
                    clearInputs();
                }
            } else {
                showAlert("Select a Hunter", "Please click on a row to delete.");
            }
        });

        // CLICK EVENT: Fill text boxes when clicking a row
        table.setOnMouseClicked(e -> {
            Hunter selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                nameInput.setText(selected.getName());
                nenInput.setText(selected.getNenType());
            }
        });

        // --- 5. LAYOUT ---
        HBox buttonBox = new HBox(10, addButton, updateButton, deleteButton);
        VBox inputs = new VBox(10, nameInput, nenInput, buttonBox);
        inputs.setPadding(new Insets(10));

        VBox root = new VBox(10, table, inputs);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 550, 500);
        primaryStage.setTitle("HxH Profiling System (Full CRUD)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void clearInputs() {
        nameInput.clear();
        nenInput.clear();
    }

    // --- DATABASE OPERATIONS ---

    // READ
    private ObservableList<Hunter> fetchHunters() {
        ObservableList<Hunter> list = FXCollections.observableArrayList();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM hunters")) {
            while (rs.next()) {
                list.add(new Hunter(rs.getString("name"), rs.getString("nen_type")));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // CREATE
    private boolean saveToDB(String name, String nen) {
        if(name.isEmpty() || nen.isEmpty()) return false;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO hunters (name, nen_type) VALUES (?, ?)")) {
            stmt.setString(1, name);
            stmt.setString(2, nen);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // UPDATE
    private boolean updateInDB(String oldName, String newName, String newNen) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement stmt = conn.prepareStatement("UPDATE hunters SET name=?, nen_type=? WHERE name=?")) {
            stmt.setString(1, newName);
            stmt.setString(2, newNen);
            stmt.setString(3, oldName);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // DELETE
    private boolean deleteFromDB(String name) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM hunters WHERE name=?")) {
            stmt.setString(1, name);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}