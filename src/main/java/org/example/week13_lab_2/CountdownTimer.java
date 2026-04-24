package org.example.week13_lab_2;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class CountdownTimer extends Application {
    private int remainingSeconds = 0;
    private Timeline timeline;
    private FadeTransition fade;

    private Label timeLabel;
    private Label statusLabel;
    private TextField inputField;

    @Override
    public void start(Stage stage) {
        inputField = new TextField();
        inputField.setPromptText("Enter minutes");

        Button startButton = new Button("Start");
        Button pauseButton = new Button("Pause / Resume");
        Button resetButton = new Button("Reset");

        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 52));

        statusLabel = new Label();

        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> updateTimer())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);

        startButton.setOnAction(e -> startTimer());
        pauseButton.setOnAction(e -> pauseResumeTimer());
        resetButton.setOnAction(e -> resetTimer());

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                inputField,
                startButton,
                pauseButton,
                resetButton,
                timeLabel,
                statusLabel
        );

        Scene scene = new Scene(root, 340, 260);
        stage.setTitle("Countdown Timer");
        stage.setScene(scene);
        stage.show();
    }

    private void startTimer() {
        String text = inputField.getText().trim();

        try {
            int minutes = Integer.parseInt(text);

            if (minutes <= 0) {
                throw new NumberFormatException();
            }

            remainingSeconds = minutes * 60;
            updateDisplay();

            if (fade != null) fade.stop();
            timeLabel.setOpacity(1.0);
            timeLabel.setStyle("-fx-text-fill: black;");

            timeline.play();

            statusLabel.setText("");

        } catch (NumberFormatException ex) {
            statusLabel.setText("Enter a valid positive number!");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    private void updateTimer() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            updateDisplay();
        } else {
            timeline.stop();
            playEndEffect();
        }
    }

    private void updateDisplay() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;

        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void pauseResumeTimer() {
        if (timeline.getStatus() == Animation.Status.RUNNING) {
            timeline.pause();
        } else if (remainingSeconds > 0) {
            timeline.play();
        }
    }

    private void resetTimer() {
        timeline.stop();
        remainingSeconds = 0;
        timeLabel.setText("00:00");

        if (fade != null) fade.stop();

        timeLabel.setOpacity(1.0);
        timeLabel.setStyle("-fx-text-fill: black;");
        statusLabel.setText("");
    }

    private void playEndEffect() {
        timeLabel.setStyle("-fx-text-fill: red;");

        fade = new FadeTransition(Duration.seconds(0.5), timeLabel);
        fade.setFromValue(1.0);
        fade.setToValue(0.1);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.setAutoReverse(true);
        fade.play();
    }

    public static void main(String[] args) {
        launch();
    }
}
