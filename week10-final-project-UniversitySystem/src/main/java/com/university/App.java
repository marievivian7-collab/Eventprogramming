package com.university;

import javafx.application.Application; // The core JavaFX Application class
import javafx.application.Platform; // Platform class for UI thread updates
import javafx.fxml.FXMLLoader; // For loading the FXML
import javafx.scene.Parent; // The root node of the scene
import javafx.scene.Scene; // The scene container
import javafx.stage.Stage; // The window

import java.util.concurrent.Executors; // For creating the scheduler
import java.util.concurrent.ScheduledExecutorService; // The scheduler interface
import java.util.concurrent.TimeUnit; // Time units for scheduling

public class App extends Application {

    private ScheduledExecutorService scheduler;

    @Override
    public void start(Stage primaryStage) throws Exception {
        // 1. Load the FXML file (keep the loader so we can reach the controller)
        FXMLLoader loader = new FXMLLoader(getClass().getResource("MainView.fxml"));
        Parent root = loader.load();
        MainController mainController = loader.getController();

        // 2. Set up the Scene and Stage
        primaryStage.setTitle("University Management System");
        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.show();

        // 3. LO3: Schedule a background task to run every 5 seconds
        // Create a scheduler with a single DAEMON thread, so it never keeps the
        // JVM alive after the window is closed.
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "heartbeat-scheduler");
            t.setDaemon(true);
            return t;
        });

        // Define a task that runs automatically
        Runnable heartbeat = () -> {
            // Print to the console every 5 seconds (simulating a background check)
            System.out.println("System Heartbeat: Checking for updates at " + new java.util.Date());

            // This runs on the scheduler thread, so UI work goes through Platform.runLater()
            Platform.runLater(mainController::onHeartbeat);
        };

        // Schedule the task: run after 0 seconds, then every 5 seconds
        scheduler.scheduleAtFixedRate(heartbeat, 0, 5, TimeUnit.SECONDS);
    }

    // Called by JavaFX when the last window closes: stop the scheduler cleanly
    @Override
    public void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    public static void main(String[] args) {
        launch(args); // Launch the application
    }
}
