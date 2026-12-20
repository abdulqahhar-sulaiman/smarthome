
package com.smarthome.ui;

import com.smarthome.service.SmartHomeFacade;
import com.smarthome.security.Household;
import com.smarthome.security.Role;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainShell extends BorderPane {

    private final SmartHomeFacade facade;
    private final Stage stage;

    private final VBox sidebar = new VBox(8);
    private final StackPane content = new StackPane();

    private final Map<String, Node> pages = new LinkedHashMap<>();
    private final Map<String, Button> buttons = new HashMap<>();

    public MainShell(SmartHomeFacade facade, Stage stage) {
        this.facade = facade;
        this.stage = stage;

        sidebar.setPadding(new Insets(12));
        sidebar.setPrefWidth(170);
        sidebar.setStyle("-fx-background-color: #2c3e50;");

        content.setPadding(new Insets(16));

        setTop(buildTopBar());
        setLeft(sidebar);
        setCenter(content);

        registerPages();
        showPage("Dashboard");
    }

    private void registerPages() {
        addPage("Dashboard",
                placeholder("Dashboard overview (Abdul)"));

        addPage("Households",
                new HouseholdsPage(facade));

        addPage("Devices",
                buildDevicesPage());

        addPage("Scenes & Rules",
                placeholder("Scenes, rules and live readings (Zainab)"));

        Household home = facade.getDefaultHousehold();

        Role role = home.getRole(facade.getCurrentUser())
                .orElse(Role.GUEST);

        addPage("Alerts",
                new AlertsPage());

        addPage("Energy",
                new EnergyPage(home, role));
    }

    public void addPage(String title, Node pageContent) {
        pages.put(title, pageContent);

        buttons.computeIfAbsent(title, t -> {
            Button button = new Button(t);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setOnAction(e -> showPage(t));

            sidebar.getChildren().add(button);
            return button;
        });
    }

    public void showPage(String title) {
        Node page = pages.get(title);

        if (page != null) {
            content.getChildren().setAll(page);
        }
    }

    public SmartHomeFacade getFacade() {
        return facade;
    }

    private HBox buildTopBar() {
        Label title = new Label("Smart Home");
        title.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label user = new Label(
                "Signed in as "
                        + facade.getCurrentUser().getDisplayName()
        );

        Button logout = new Button("Log out");

        logout.setOnAction(e -> {
            facade.logout();
            stage.getScene().setRoot(
                    new LoginView(facade, stage)
            );
        });

        HBox bar = new HBox(12, title, spacer, user, logout);

        bar.setPadding(new Insets(10, 16, 10, 16));
        bar.setStyle("-fx-background-color: #ecf0f1;");

        return bar;
    }

    private Node placeholder(String text) {
        Label label = new Label(text);

        label.setStyle(
                "-fx-font-size: 16px; -fx-text-fill: #7f8c8d;"
        );

        return new StackPane(label);
    }

    private Node buildDevicesPage() {
        Household home = facade.getDefaultHousehold();

        Role role = home.getRole(facade.getCurrentUser())
                .orElse(Role.GUEST);

        if (!role.canControlAnyDevice()) {
            return placeholder(
                    "Guests cannot manage the device tree. "
                            + "Ask the household owner for access."
            );
        }

        return new DeviceDashboardPane(home.getRoot());
    }
}
