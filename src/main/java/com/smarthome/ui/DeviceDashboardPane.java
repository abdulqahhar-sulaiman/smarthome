package com.smarthome.ui;

import com.smarthome.device.Configurable;
import com.smarthome.device.Device;
import com.smarthome.group.DeviceGroup;
import com.smarthome.state.StatefulDevice;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Map;

public class DeviceDashboardPane extends BorderPane {
    private final TreeView<Device> tree = new TreeView<>();
    private final VBox detail = new VBox(10);

    public DeviceDashboardPane(Device root) {
        tree.setRoot(buildTree(root));
        tree.setPrefWidth(280);
        tree.setCellFactory(tv -> new TreeCell<Device>() {
            @Override
            protected void updateItem(Device item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null
                        ? null
                        : item.getName() + (item.isOn() ? "  (on)" : "  (off)"));
            }
        });
        tree.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, sel) -> showDetail(sel == null ? null : sel.getValue()));

        detail.setPadding(new Insets(16));
        setLeft(tree);
        setCenter(detail);
        showDetail(null);
    }

    private TreeItem<Device> buildTree(Device d) {
        TreeItem<Device> item = new TreeItem<>(d);
        item.setExpanded(true);
        if (d instanceof DeviceGroup g) {
            for (Device child : g.getChildren()) {
                item.getChildren().add(buildTree(child));
            }
        }
        return item;
    }

    private void showDetail(Device d) {
        detail.getChildren().clear();
        if (d == null) {
            detail.getChildren().add(new Label("Select a device, room or floor."));
            return;
        }
        Label title = new Label(d.getName());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label status = new Label(d.getStatus());
        status.setWrapText(true);

        Button on = new Button("Turn on");
        Button off = new Button("Turn off");
        on.setOnAction(e -> { d.turnOn(); refresh(d, status); });
        off.setOnAction(e -> { d.turnOff(); refresh(d, status); });

        detail.getChildren().addAll(title, status, new HBox(8, on, off));

        if (d instanceof Configurable c) addSettings(c, d, status);
        if (d instanceof StatefulDevice s) addConnectionControls(s, d, status);
    }

    private void refresh(Device d, Label status) {
        status.setText(d.getStatus());
        tree.refresh();
    }

    private void addSettings(Configurable c, Device d, Label status) {
        detail.getChildren().addAll(new Separator(), new Label("Settings"));
        for (Map.Entry<String, Integer> entry : c.getAllSettings().entrySet()) {
            String key = entry.getKey();
            double min = 0, max = 100, tick = 25;
            if (key.equals("targetTemp")) {
                min = 16; max = 30; tick = 2;
            } else if (key.equals("loadWatts")) {
                min = 0; max = 2000; tick = 500;
            }
            Slider slider = new Slider(min, max, entry.getValue());
            slider.setShowTickLabels(true);
            slider.setShowTickMarks(true);
            slider.setMajorTickUnit(tick);
            Label valueLabel = new Label(key + ": " + entry.getValue());
            slider.valueProperty().addListener((obs, o, n) -> {
                int v = (int) Math.round(n.doubleValue());
                c.setSetting(key, v);
                valueLabel.setText(key + ": " + v);
                status.setText(d.getStatus());
            });
            detail.getChildren().addAll(valueLabel, slider);
        }
    }

    private void addConnectionControls(StatefulDevice s, Device d, Label status) {
        detail.getChildren().addAll(new Separator(), new Label("Connection"));
        Button connect = new Button("Connect");
        Button disconnect = new Button("Disconnect");
        Button fault = new Button("Report fault");
        Button repair = new Button("Repair");
        connect.setOnAction(e -> { s.connect(); refresh(d, status); });
        disconnect.setOnAction(e -> { s.disconnect(); refresh(d, status); });
        fault.setOnAction(e -> { s.reportFault(); refresh(d, status); });
        repair.setOnAction(e -> { s.repair(); refresh(d, status); });
        detail.getChildren().add(new HBox(8, connect, disconnect, fault, repair));
    }
}