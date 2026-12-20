package com.smarthome.ui;

import com.smarthome.device.Device;
import com.smarthome.group.DeviceGroup;
import com.smarthome.security.Household;
import com.smarthome.security.Role;
import com.smarthome.service.SmartHomeFacade;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.util.List;

public class DashboardPage extends VBox {
    private final SmartHomeFacade facade;
    private final Household home;
    private final HBox cards = new HBox(12);
    private final Label message = new Label();

    public DashboardPage(SmartHomeFacade facade) {
        this.facade = facade;
        this.home = facade.getDefaultHousehold();
        setSpacing(14);
        setPadding(new Insets(8));

        Role role = home.getRole(facade.getCurrentUser()).orElse(Role.GUEST);

        Label title = new Label("Welcome, " + facade.getCurrentUser().getDisplayName());
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label subtitle = new Label(home.getName() + "   |   Your role: " + role);
        subtitle.setStyle("-fx-text-fill: #7f8c8d;");

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> reload());
        HBox actions = new HBox(8, refresh);
        if (role.canControlAnyDevice()) {
            Button allOff = new Button("Turn all devices off");
            allOff.setOnAction(e -> turnAllOff());
            actions.getChildren().add(allOff);
        }

        getChildren().addAll(title, subtitle, cards, actions, message);
        reload();
    }

    private void reload() {
        List<Device> devices = facade.getProtectedLeafDevices(home);
        long on = devices.stream().filter(Device::isOn).count();
        int rooms = countGroups(home.getRoot()) - 1;

        cards.getChildren().setAll(
                card("Members", String.valueOf(home.getMembers().size())),
                card("Rooms and groups", String.valueOf(rooms)),
                card("Devices", String.valueOf(devices.size())),
                card("Devices on", String.valueOf(on)));
    }

    private void turnAllOff() {
        try {
            facade.turnAllOff(home);
            reload();
            showInfo("All devices turned off.");
        } catch (SecurityException ex) {
            showError(ex.getMessage());
        }
    }

    private int countGroups(Device d) {
        if (d instanceof DeviceGroup g) {
            int n = 1;
            for (Device child : g.getChildren()) {
                n += countGroups(child);
            }
            return n;
        }
        return 0;
    }

    private VBox card(String label, String value) {
        Label number = new Label(value);
        number.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");
        Label text = new Label(label);
        text.setStyle("-fx-text-fill: #7f8c8d;");
        VBox box = new VBox(4, number, text);
        box.setPadding(new Insets(16));
        box.setPrefWidth(150);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 10;"
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 8, 0, 0, 2);");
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