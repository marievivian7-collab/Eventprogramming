package com.university;

import javafx.collections.FXCollections; // Utility for lists
import javafx.collections.ObservableList; // Observable list interface
import javafx.concurrent.Task; // The Task class for background threads
import javafx.fxml.FXML; // The FXML annotation
import javafx.scene.control.*; // Imports all UI controls (Button, Label, TextField, TableView)
import javafx.scene.paint.Color;

import java.sql.Connection; // Connection interface
import java.sql.PreparedStatement; // PreparedStatement for SQL
import java.sql.SQLIntegrityConstraintViolationException;

public class StudentController {

    // The @FXML annotation connects these variables to the fx:id in the FXML file
    @FXML private TextField regField; // The reg number input field
    @FXML private TextField firstNameField; // The first name input field
    @FXML private TextField lastNameField; // The last name input field
    @FXML private TableView<Student> studentTable; // The table displaying students
    @FXML private TableColumn<Student, String> colReg; // Table column for Reg Number
    @FXML private TableColumn<Student, String> colFirst; // Table column for First Name
    @FXML private TableColumn<Student, String> colLast; // Table column for Last Name
    @FXML private Label statusLabel; // The status message label
    @FXML private Button saveButton; // The save button

    // This list holds the data that the TableView displays
    private final ObservableList<Student> studentList = FXCollections.observableArrayList();

    // The initialize() method is automatically called when the FXML loads
    @FXML
    public void initialize() {
        // 1. Connect the TableColumns to the Student properties (Week 8 skill)
        colReg.setCellValueFactory(cellData -> cellData.getValue().regNumberProperty());
        colFirst.setCellValueFactory(cellData -> cellData.getValue().firstNameProperty());
        colLast.setCellValueFactory(cellData -> cellData.getValue().lastNameProperty());

        // 2. Tell the TableView to use our studentList
        studentTable.setItems(studentList);

        // 3. Disable the Save button if the text fields are empty (Week 8 Binding)
        saveButton.disableProperty().bind(
            regField.textProperty().isEmpty() // If reg field is empty
            .or(firstNameField.textProperty().isEmpty()) // OR first name is empty
            .or(lastNameField.textProperty().isEmpty()) // OR last name is empty
        );

        // 4. Load the initial data from the database
        loadStudents();
    }

    // This method is triggered when the user clicks "Save Student"
    @FXML
    private void handleSaveStudent() {
        // Get the text the user typed into the fields
        String reg = regField.getText().trim();
        String fName = firstNameField.getText().trim();
        String lName = lastNameField.getText().trim();

        // Create a Background Task to save the data (Producer-Consumer Pattern)
        Task<Void> saveTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                // The SQL query to insert a new student
                String sql = "INSERT INTO students (registration_number, first_name, last_name, email) "
                        + "VALUES (?, ?, ?, ?)";

                // Connect and execute
                try (Connection conn = DatabaseUtil.getConnection();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, reg); // Replace 1st ? with reg
                    stmt.setString(2, fName); // Replace 2nd ? with first name
                    stmt.setString(3, lName); // Replace 3rd ? with last name
                    stmt.setString(4, reg + "@riarauniversity.ac.ke"); // Generate an email
                    stmt.executeUpdate(); // Execute the insert
                }
                return null;
            }
        };

        // When the background task succeeds, update the UI (runs on the FX thread)
        saveTask.setOnSucceeded(e -> {
            showStatus("Student " + reg + " saved successfully!", Color.GREEN);
            regField.clear(); firstNameField.clear(); lastNameField.clear(); // Clear fields
            loadStudents(); // Refresh the table to show the new student
        });

        // When it fails (DB down, wrong password, duplicate reg number...) tell the user
        saveTask.setOnFailed(e -> {
            Throwable ex = saveTask.getException();
            if (ex instanceof SQLIntegrityConstraintViolationException) {
                showStatus("Registration number " + reg + " already exists.", Color.RED);
            } else {
                showStatus("Could not save: " + ex.getMessage(), Color.RED);
            }
        });

        showStatus("Saving...", Color.BLUE);
        // Start the task on a background thread
        startInBackground(saveTask);
    }

    @FXML
    private void handleRefresh() {
        loadStudents();
    }

    // Method to load students from the database
    private void loadStudents() {
        // Create our custom background task
        LoadStudentsTask task = new LoadStudentsTask();

        // When the task finishes, update the UI
        task.setOnSucceeded(e -> {
            // Get the list returned by the task and put it in our TableView
            studentList.setAll(task.getValue());
            showStatus("Loaded " + studentList.size() + " students from database.", Color.BLUE);
        });

        task.setOnFailed(e -> showStatus(
                "Could not load students: " + task.getException().getMessage()
                + "  (Is MySQL running? Is the password in DatabaseUtil correct?)", Color.RED));

        showStatus("Loading students...", Color.BLUE);
        // Start the task on a new background thread
        startInBackground(task);
    }

    private void showStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setTextFill(color);
    }

    // Daemon threads so an unfinished query never keeps the app alive after closing
    static void startInBackground(Task<?> task) {
        Thread worker = new Thread(task, "db-worker");
        worker.setDaemon(true);
        worker.start();
    }
}
