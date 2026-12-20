package com.smarthome.ui;

import com.smarthome.device.Device;
import com.smarthome.security.Household;
import com.smarthome.service.SmartHomeFacade;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Devices page for guests: every action goes through the protection Proxy. */
public class GuestDevicesPage extends VBox {
    private final Label message = new Label();

    public GuestDevicesPage(SmartHomeFacade facade, Household home) {
        setSpacing(10);
        setPadding(new Insets(8));

        Label title = new Label("Devices in " + home.getName());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label hint = new Label("You can see all devices, but you can only control the ones the owner granted you.");
        hint.setWrapText(true);

        VBox rows = new VBox(8);
        for (Device d : facade.getProtectedLeafDevices(home)) {
            rows.getChildren().add(buildRow(d));
        }
        if (rows.getChildren().isEmpty()) {
            rows.getChildren().add(new Label("No devices have been added yet."));
        }

        ScrollPane scroll = new ScrollPane(rows);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(title, hint, scroll, message);
    }

    private HBox buildRow(Device d) {
        Label name = new Label(d.getName());
        name.setPrefWidth(160);
        name.setStyle("-fx-font-weight: bold;");

        Label status = new Label(d.getStatus());
        status.setWrapText(true);
        HBox.setHgrow(status, Priority.ALWAYS);
        status.setMaxWidth(Double.MAX_VALUE);

        Button on = new Button("Turn on");
        Button off = new Button("Turn off");
        on.setOnAction(e -> run(d::turnOn, d, status));
        off.setOnAction(e -> run(d::turnOff, d, status));

        return new HBox(10, name, status, on, off);
    }

    private void run(Runnable action, Device d, Label status) {
        try {
            action.run();
            status.setText(d.getStatus());
            message.setText("");
        } catch (SecurityException ex) {
            message.setStyle("-fx-text-fill: #c0392b;");
            message.setText(ex.getMessage());
        }
    }
}