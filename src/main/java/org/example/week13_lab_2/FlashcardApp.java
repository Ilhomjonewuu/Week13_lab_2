package org.example.week13_lab_2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.io.*;
import java.util.ArrayList;

public class FlashcardApp extends Application {

    private ArrayList<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean showingQuestion = true;

    private Label indexLabel;
    private Label cardLabel;

    private final String FILE_NAME = "cards.txt";

    @Override
    public void start(Stage stage) {

        loadCards();

        if (cards.isEmpty()) {
            Label emptyLabel = new Label("No cards found. Add cards to cards.txt and restart.");
            VBox root = new VBox(emptyLabel);
            root.setAlignment(Pos.CENTER);
            Scene scene = new Scene(root, 480, 300);
            stage.setScene(scene);
            stage.setTitle("Flashcard App");
            stage.show();
            return;
        }

        indexLabel = new Label();
        indexLabel.setFont(new Font(14));

        cardLabel = new Label();
        cardLabel.setFont(new Font(20));
        cardLabel.setWrapText(true);
        cardLabel.setAlignment(Pos.CENTER);
        cardLabel.setMaxWidth(400);
        cardLabel.setStyle("-fx-padding: 20; -fx-background-color: lightblue;");

        updateCard();

        Button flipButton = new Button("Flip");
        Button nextButton = new Button("Next");
        Button prevButton = new Button("Previous");

        flipButton.setOnAction(e -> flipCard());
        nextButton.setOnAction(e -> nextCard());
        prevButton.setOnAction(e -> previousCard());

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                indexLabel,
                cardLabel,
                flipButton,
                nextButton,
                prevButton
        );

        Scene scene = new Scene(root, 480, 300);
        stage.setTitle("Flashcard App");
        stage.setScene(scene);
        stage.show();
    }

    private void loadCards() {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    cards.add(parts);
                }
            }

            reader.close();

        } catch (IOException e) {

        }
    }

    private void updateCard() {
        String[] card = cards.get(currentIndex);

        indexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());

        if (showingQuestion) {
            cardLabel.setText(card[0]);
            cardLabel.setStyle("-fx-padding: 20; -fx-background-color: lightblue;");
        } else {
            cardLabel.setText(card[1]);
            cardLabel.setStyle("-fx-padding: 20; -fx-background-color: lightgreen;");
        }
    }

    private void flipCard() {
        showingQuestion = !showingQuestion;
        updateCard();
    }

    private void nextCard() {
        currentIndex = (currentIndex + 1) % cards.size();
        showingQuestion = true;
        updateCard();
    }

    private void previousCard() {
        currentIndex = (currentIndex - 1 + cards.size()) % cards.size();
        showingQuestion = true;
        updateCard();
    }

    public static void main(String[] args) {
        launch();
    }
}
