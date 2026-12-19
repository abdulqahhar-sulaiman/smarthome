package com.smarthome.ui;

import com.smarthome.service.SmartHomeFacade;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView extends StackPane {
    private final Label message = new Label();

    public LoginView(SmartHomeFacade facade, Stage stage) {
        Tab loginTab = new Tab("Log in");
        Tab registerTab = new Tab("Register");
        TabPane tabs = new TabPane(loginTab, registerTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        loginTab.setContent(buildLogin(facade, stage));
        registerTab.setContent(buildRegister(facade, tabs, loginTab));

        Label title = new Label("Smart Home");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox card = new VBox(16, title, tabs, message);
        card.setMaxWidth(380);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        card.setPadding(new Insets(24));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 12, 0, 0, 2);");

        setStyle("-fx-background-color: #f0f2f5;");
        getChildren().add(card);
    }

    private VBox buildLogin(SmartHomeFacade facade, Stage stage) {
        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button login = new Button("Log in");
        login.setMaxWidth(Double.MAX_VALUE);
        login.setDefaultButton(true);
        login.setOnAction(e -> {
            try {
                facade.login(username.getText(), password.getText());
                stage.getScene().setRoot(new MainShell(facade, stage));
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        VBox box = new VBox(10, username, password, login);
        box.setPadding(new Insets(16, 0, 0, 0));
        return box;
    }

    private VBox buildRegister(SmartHomeFacade facade, TabPane tabs, Tab loginTab) {
        TextField username = new TextField();
        username.setPromptText("Username");
        TextField displayName = new TextField();
        displayName.setPromptText("Display name");
        PasswordField password = new PasswordField();
        password.setPromptText("Password (6+ characters)");
        PasswordField confirm = new PasswordField();
        confirm.setPromptText("Confirm password");

        Button register = new Button("Create account");
        register.setMaxWidth(Double.MAX_VALUE);
        register.setOnAction(e -> {
            if (!password.getText().equals(confirm.getText())) {
                showError("Passwords do not match");
                return;
            }
            try {
                facade.register(username.getText(), displayName.getText(), password.getText());
                username.clear();
                displayName.clear();
                password.clear();
                confirm.clear();
                tabs.getSelectionModel().select(loginTab);
                showInfo("Account created. Please log in.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        VBox box = new VBox(10, username, displayName, password, confirm, register);
        box.setPadding(new Insets(16, 0, 0, 0));
        return box;
    }

    private void showError(String text) {
        message.setStyle("-fx-text-fill: #c0392b;");
        message.setText(text);
    }

    private void showInfo(String text) {
        message.setStyle("-fx-text-fill: #1e8449;");
        message.setText(text);
    }
}