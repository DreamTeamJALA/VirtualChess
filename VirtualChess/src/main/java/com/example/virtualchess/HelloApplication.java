package com.example.virtualchess;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.image.Image;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/com/example/virtualchess/images/icon.png")));
        // Load the hello-view.fxml file
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));

        // Create a scene with the content from the FXML file
        Scene scene = new Scene(fxmlLoader.load(), 1130, 935); // Changed the size to fit the board
        // Set the window title
        stage.setTitle("Chess Board");

        // Show the scene on the main stage
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        // Launch the JavaFX application
        launch();
    }
}
