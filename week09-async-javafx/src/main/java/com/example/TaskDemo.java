package com.example;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class TaskDemo extends Application {

    @Override
    public void start(Stage primaryStage) {
        Label statusLabel = new Label("Ready");
        Button startButton = new Button("Start Background Task");

        startButton.setOnAction(e -> {
            statusLabel.setText("Processing...");
            // JavaFX buttons use setDisable(true) - there is no setEnabled() in JavaFX
            startButton.setDisable(true); // Prevent double-clicking

            // 1. Create a Background Task
            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    // THIS RUNS IN THE BACKGROUND (Off the UI Thread)
                    System.out.println("call() running on: " + Thread.currentThread().getName());
                    Thread.sleep(5000);
                    return null;
                }
            };

            // 2. What to do when the task succeeds.
            // setOnSucceeded handlers are ALREADY called on the JavaFX Application
            // Thread, so the label can be updated directly here.
            task.setOnSucceeded(event -> {
                System.out.println("onSucceeded running on: " + Thread.currentThread().getName());
                statusLabel.setText("Task Complete!");
                startButton.setDisable(false);
            });

            task.setOnFailed(event -> {
                statusLabel.setText("Task failed: " + task.getException().getMessage());
                startButton.setDisable(false);
            });

            // 3. Start the task on a new Thread
            Thread worker = new Thread(task);
            worker.setDaemon(true); // don't keep the app alive after the window closes
            worker.start();
        });

        VBox root = new VBox(20, startButton, statusLabel);
        root.setStyle("-fx-padding: 20; -fx-alignment: center;");

        Scene scene = new Scene(root, 400, 200);
        primaryStage.setTitle("Task Demo - The Fix");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
