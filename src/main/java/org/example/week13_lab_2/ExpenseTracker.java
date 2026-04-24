package org.example.week13_lab_2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.io.*;

public class ExpenseTracker extends Application {
    private TextField categoryField;
    private TextField amountField;
    private TextField noteField;
    private Label statusLabel;
    private TextArea summaryArea;
    private final String FILE_NAME = "expenses.txt";

    @Override
    public void start(Stage stage) {
        categoryField = new TextField();
        amountField = new TextField();
        noteField = new TextField();

        Label categoryLabel = new Label("Category:");
        Label amountLabel = new Label("Amount:");
        Label noteLabel = new Label("Note:");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        grid.add(categoryLabel, 0, 0);
        grid.add(categoryField, 1, 0);

        grid.add(amountLabel, 0, 1);
        grid.add(amountField, 1, 1);

        grid.add(noteLabel, 0, 2);
        grid.add(noteField, 1, 2);

        Button addButton = new Button("Add Expense");
        Button showButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");

        statusLabel = new Label();

        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(200);

        addButton.setOnAction(e -> addExpense());

        showButton.setOnAction(e -> showSummary());

        clearButton.setOnAction(e -> clearFields());

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                grid,
                addButton,
                showButton,
                clearButton,
                statusLabel,
                summaryArea
        );

        Scene scene = new Scene(root, 460, 420);
        stage.setTitle("Expense Tracker");
        stage.setScene(scene);
        stage.show();
    }

    private void addExpense() {
        String category = categoryField.getText().trim();
        String amountText = amountField.getText().trim();
        String note = noteField.getText().trim();
        if (category.isEmpty() || amountText.isEmpty()) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Category and Amount are required!");
            return;
        }
        try {
            double amount = Double.parseDouble(amountText);

            BufferedWriter writer = new BufferedWriter(
                    new FileWriter(FILE_NAME, true)
            );

            writer.write(category + "|" + amount + "|" + note);
            writer.newLine();
            writer.close();

            statusLabel.setTextFill(Color.GREEN);
            statusLabel.setText("Saved!");

        } catch (NumberFormatException ex) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Invalid amount!");
        } catch (IOException ex) {
            statusLabel.setTextFill(Color.RED);
            statusLabel.setText("Error saving file!");
        }
    }

    private void showSummary() {
        summaryArea.clear();
        double total = 0;

        try {
            BufferedReader reader = new BufferedReader(
                    new FileReader(FILE_NAME)
            );

            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length >= 2) {
                    String category = parts[0];
                    double amount = Double.parseDouble(parts[1]);
                    String note = parts.length > 2 ? parts[2] : "";

                    total += amount;

                    summaryArea.appendText(
                            category + " --- $" +
                                    String.format("%.2f", amount) +
                                    " (" + note + ")\n"
                    );
                }
            }

            reader.close();

            summaryArea.appendText("\nTotal: $" + String.format("%.2f", total));

        } catch (FileNotFoundException ex) {
            summaryArea.setText("No expenses recorded yet.");
        } catch (IOException ex) {
            summaryArea.setText("Error reading file.");
        }
    }

    private void clearFields() {
        categoryField.clear();
        amountField.clear();
        noteField.clear();
        statusLabel.setText("");
    }

    public static void main(String[] args) {
        launch();
    }
}
