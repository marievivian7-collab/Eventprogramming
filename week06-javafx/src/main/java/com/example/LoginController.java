package com.example;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;

public class LoginController {

    // The @FXML annotation injects the UI component from the FXML file
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    // Extra label (not in the handbook) so the result is visible in the window too
    @FXML private Label messageLabel;

    // Linked in login.fxml with onAction="#handleLoginButtonAction"
    @FXML
    private void handleLoginButtonAction() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Error: Fields cannot be empty.");
            show("Fields cannot be empty.", Color.RED);
            return;
        }

        System.out.println("Attempting login for: " + username);

        // In a real app, you would check the database here
        if (username.equals("admin") && password.equals("password123")) {
            System.out.println("Login Successful!");
            show("Login Successful!", Color.GREEN);
            usernameField.setText("");
            passwordField.setText("");
        } else {
            System.out.println("Login Failed!");
            show("Login Failed!", Color.RED);
        }
    }

    private void show(String text, Color color) {
        messageLabel.setText(text);
        messageLabel.setTextFill(color);
    }
}
