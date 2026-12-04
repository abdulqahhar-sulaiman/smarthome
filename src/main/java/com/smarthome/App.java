package com.smarthome;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        Label label = new Label("Smart Home: JavaFX is working!");
        stage.setScene(new Scene(new StackPane(label), 480, 280));
        stage.setTitle("Smart Home Dashboard");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}