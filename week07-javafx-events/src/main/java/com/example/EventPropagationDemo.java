package com.example;

import javafx.application.Application;
import javafx.event.EventTarget;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class EventPropagationDemo extends Application {

    @Override
    public void start(Stage primaryStage) {
        Label logLabel = new Label("Click the button...");
        Button btn = new Button("Click Me!");

        // Extra: lets me try e.consume() without editing the code
        CheckBox consumeBox = new CheckBox("Consume the click in the FILTER");

        VBox root = new VBox(20, logLabel, btn, consumeBox);
        root.setStyle("-fx-padding: 20; -fx-alignment: center;");

        // 1. EVENT FILTER (Capturing Phase - Top Down)
        // This fires BEFORE the event reaches the button
        root.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            System.out.println("1. [FILTER] Root intercepted the click!");

            // Only block clicks aimed at the button, so the checkbox stays usable
            if (consumeBox.isSelected() && isInside(e.getTarget(), btn)) {
                e.consume();
                System.out.println("   (filter consumed it - nobody else will see it)");
                logLabel.setText("Click was blocked by the filter!");
            }
        });

        // 2. EVENT HANDLER ON ROOT (Bubbling Phase - Bottom Up)
        // This fires AFTER the button handles the event, as it bubbles up
        root.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            System.out.println("3. [HANDLER] Root saw the click bubbling up!");
        });

        // 3. EVENT HANDLER ON BUTTON (Bubbling Phase - Target)
        btn.setOnMouseClicked(e -> {
            System.out.println("2. [HANDLER] Button was clicked!");
            logLabel.setText("Button was clicked!");
        });

        Scene scene = new Scene(root, 400, 300);
        primaryStage.setTitle("Event Propagation");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // True if the click target is the node itself or one of its inner parts
    // (e.g. the text inside the button)
    private static boolean isInside(EventTarget target, Node node) {
        Node n = target instanceof Node ? (Node) target : null;
        while (n != null) {
            if (n == node) return true;
            n = n.getParent();
        }
        return false;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
