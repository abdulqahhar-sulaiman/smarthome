package com.smarthome;

import com.smarthome.service.SmartHomeFacade;
import com.smarthome.ui.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    private final SmartHomeFacade facade = new SmartHomeFacade();

    @Override
    public void start(Stage stage) {
        stage.setTitle("Smart Home Dashboard");
        stage.setScene(new Scene(new LoginView(facade, stage), 900, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}