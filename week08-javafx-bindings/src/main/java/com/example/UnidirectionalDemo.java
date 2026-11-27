package com.example;

import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class UnidirectionalDemo extends Application {

    @Override
    public void start(Stage primaryStage) {
        TextField nameField = new TextField();
        nameField.setPromptText("Type your name here...");

        Label greetingLabel = new Label("Hello, Guest");
        Label lengthLabel = new Label();

        VBox root = new VBox(20, nameField, greetingLabel, lengthLabel);
        root.setStyle("-fx-padding: 20; -fx-alignment: center;");

        // ---- UNIDIRECTIONAL BINDING ----
        // As the TextField changes, the Label updates automatically.
        greetingLabel.textProperty().bind(
            nameField.textProperty().concat(", welcome!")
        );

        // Extra: a live character counter, also with no listener code
        lengthLabel.textProperty().bind(
            Bindings.format("Your name has %d characters", nameField.textProperty().length())
        );

        Scene scene = new Scene(root, 400, 200);
        primaryStage.setTitle("Unidirectional Binding");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
