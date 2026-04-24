package org.example.week13_lab_2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ContactBook extends Application {
    private Stage stage;
    private ListView<String> listView;
    private Label statusLabel1;
    private Label statusLabel2;
    private final String FILE_NAME = "contacts.txt";
    private Scene scene1;
    private Scene scene2;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        scene1 = createListScene();
        scene2 = createAddScene();

        stage.setTitle("Contact Book");
        stage.setScene(scene1);
        stage.show();

        loadContacts();
    }

    private Scene createListScene() {
        listView = new ListView<>();

        Button addButton = new Button("Add New");
        Button deleteButton = new Button("Delete Selected");
        Button refreshButton = new Button("Refresh");
        statusLabel1 = new Label();

        addButton.setOnAction(e -> stage.setScene(scene2));

        deleteButton.setOnAction(e -> deleteSelected());

        refreshButton.setOnAction(e -> loadContacts());

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(
                listView,
                addButton,
                deleteButton,
                refreshButton,
                statusLabel1
        );

        return new Scene(root, 480, 380);
    }

    private Scene createAddScene() {
        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);

        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");

        statusLabel2 = new Label();

        saveButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                statusLabel2.setText("All fields are required!");
                statusLabel2.setStyle("-fx-text-fill: red;");
                return;
            }

            try (BufferedWriter writer = new BufferedWriter(
                    new FileWriter(FILE_NAME, true))) {

                writer.write(name + "|" + phone + "|" + email);
                writer.newLine();

                nameField.clear();
                phoneField.clear();
                emailField.clear();
                statusLabel2.setText("");

                loadContacts();

                stage.setScene(scene1);

            } catch (IOException ex) {
                statusLabel2.setText("Error saving contact!");
                statusLabel2.setStyle("-fx-text-fill: red;");
            }
        });

        cancelButton.setOnAction(e -> {
            nameField.clear();
            phoneField.clear();
            emailField.clear();
            statusLabel2.setText("");
            stage.setScene(scene1);
        });

        VBox root = new VBox(16);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                grid,
                saveButton,
                cancelButton,
                statusLabel2
        );

        return new Scene(root, 480, 380);
    }

    private void loadContacts() {
        listView.getItems().clear();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(FILE_NAME))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    String display = parts[0] + " --- " + parts[1] + "@" + parts[2];
                    listView.getItems().add(display);
                }
            }
            statusLabel1.setText("");

        } catch (FileNotFoundException e) {
            statusLabel1.setText("No contacts yet.");
        } catch (IOException e) {
            statusLabel1.setText("Error reading file.");
        }
    }

    private void deleteSelected() {
        int selectedIndex = listView.getSelectionModel().getSelectedIndex();
        if (selectedIndex == -1) {
            statusLabel1.setText("Select a contact first!");
            return;
        }
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(FILE_NAME))) {

            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }

        } catch (IOException e) {
            statusLabel1.setText("Error reading file.");
            return;
        }

        lines.remove(selectedIndex);
        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(FILE_NAME))) {

            for (String l : lines) {
                writer.write(l);
                writer.newLine();
            }

            loadContacts();

        } catch (IOException e) {
            statusLabel1.setText("Error updating file.");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}

