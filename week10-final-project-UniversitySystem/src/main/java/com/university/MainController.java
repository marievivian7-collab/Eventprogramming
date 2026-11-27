package com.university;

import javafx.concurrent.Task;
import javafx.fxml.FXML; // FXML annotation
import javafx.fxml.FXMLLoader; // Loads FXML files
import javafx.scene.Parent; // Root node
import javafx.scene.control.Label; // Label control
import javafx.scene.layout.StackPane; // StackPane layout
import javafx.scene.layout.VBox;

import java.io.IOException; // For IO errors
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class MainController {

    // This connects to the StackPane in MainView.fxml
    @FXML private StackPane centerPane;
    // Status bar at the bottom, updated by the scheduler in App (LO3)
    @FXML private Label heartbeatLabel;

    // Dashboard content, kept so the scheduler can refresh it
    private final Label studentCountLabel = new Label("Total students: ...");
    private boolean dashboardVisible = false;

    // Show the dashboard when the window opens
    @FXML
    public void initialize() {
        showDashboard();
    }

    // Triggered when the Dashboard button is clicked
    @FXML
    private void showDashboard() {
        Label title = new Label("Welcome to the University Dashboard!");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        studentCountLabel.setStyle("-fx-font-size: 16px;");
        Label hint = new Label("The student count refreshes automatically every 5 seconds.");
        VBox dashboard = new VBox(15, title, studentCountLabel, hint);
        centerPane.getChildren().setAll(dashboard);
        dashboardVisible = true;
        refreshStudentCount();
    }

    // Triggered when the Students button is clicked
    @FXML
    private void showStudents() {
        try {
            // Load the StudentView.fxml file
            Parent studentView = FXMLLoader.load(getClass().getResource("StudentView.fxml"));
            // Replace the center content with the StudentView
            centerPane.getChildren().setAll(studentView);
            dashboardVisible = false;
        } catch (IOException e) {
            // Print an error if the file isn't found
            e.printStackTrace();
        }
    }

    // Called by the ScheduledExecutorService in App every 5 seconds.
    // App wraps the call in Platform.runLater(), so this runs on the FX thread.
    public void onHeartbeat() {
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        heartbeatLabel.setText("System heartbeat: last checked for updates at " + time);
        if (dashboardVisible) {
            refreshStudentCount();
        }
    }

    // Count the students in a background Task so the UI never waits for MySQL
    private void refreshStudentCount() {
        Task<Integer> countTask = new Task<>() {
            @Override
            protected Integer call() throws Exception {
                try (Connection conn = DatabaseUtil.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM students");
                     ResultSet rs = stmt.executeQuery()) {
                    rs.next();
                    return rs.getInt(1);
                }
            }
        };
        countTask.setOnSucceeded(e -> studentCountLabel.setText("Total students: " + countTask.getValue()));
        countTask.setOnFailed(e -> studentCountLabel.setText(
                "Total students: unavailable (database not reachable)"));
        StudentController.startInBackground(countTask);
    }
}
