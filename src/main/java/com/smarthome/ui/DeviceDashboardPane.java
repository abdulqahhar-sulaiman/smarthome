package com.smarthome.ui;

import com.smarthome.factory.DeviceFactory;
import com.smarthome.factory.VendorAFactory;
import com.smarthome.factory.VendorBFactory;
import com.smarthome.device.Configurable;
import com.smarthome.device.Device;
import com.smarthome.group.DeviceGroup;
import com.smarthome.simulated.DimmableLight;
import com.smarthome.simulated.SmartPlug;
import com.smarthome.simulated.TemperatureSensor;
import com.smarthome.simulated.Thermostat;
import com.smarthome.state.StatefulDevice;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DeviceDashboardPane extends BorderPane {
    private final Device root;
    private final TreeView<Device> tree = new TreeView<>();
    private final VBox detail = new VBox(10);
    private int counter = 1;

    public DeviceDashboardPane(Device root) {
        this.root = root;
        tree.setRoot(buildTree(root));
        tree.setPrefWidth(300);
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

        Button addDevice = new Button("Add device");
        Button addGroup = new Button("Add room/group");
        Button remove = new Button("Remove");
        addDevice.setOnAction(e -> addDevice());
        addGroup.setOnAction(e -> addGroup());
        remove.setOnAction(e -> removeSelected());
        HBox toolbar = new HBox(8, addDevice, addGroup, remove);
        toolbar.setPadding(new Insets(8));

        VBox left = new VBox(toolbar, tree);
        VBox.setVgrow(tree, Priority.ALWAYS);

        detail.setPadding(new Insets(16));
        setLeft(left);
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

    private void reload() {
        tree.setRoot(buildTree(root));
        showDetail(null);
    }

    private void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private DeviceGroup selectedGroup() {
        TreeItem<Device> sel = tree.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return root instanceof DeviceGroup g ? g : null;
        }
        if (sel.getValue() instanceof DeviceGroup g) {
            return g;
        }
        TreeItem<Device> parent = sel.getParent();
        return parent != null && parent.getValue() instanceof DeviceGroup pg ? pg : null;
    }

    private void addDevice() {
        DeviceGroup group = selectedGroup();
        if (group == null) {
            info("Select a room or group first.");
            return;
        }
        ChoiceDialog<String> typeDialog = new ChoiceDialog<>("Dimmable light", List.of(
                "Dimmable light",
                "Smart plug",
                "Thermostat",
                "Temperature sensor",
                "Vendor A light",
                "Vendor A plug",
                "Vendor B light",
                "Vendor B plug"
        ));
        typeDialog.setTitle("Add device");
        typeDialog.setHeaderText("Add to " + group.getName());
        typeDialog.setContentText("Type:");
        Optional<String> type = typeDialog.showAndWait();
        if (type.isEmpty()) return;

        TextInputDialog nameDialog = new TextInputDialog(type.get());
        nameDialog.setTitle("Add device");
        nameDialog.setHeaderText("Name the new device");
        nameDialog.setContentText("Name:");
        Optional<String> name = nameDialog.showAndWait();
        if (name.isEmpty() || name.get().isBlank()) return;

        group.add(createDevice(type.get(), "N" + (counter++), name.get().trim()));
        reload();
    }

    private Device createDevice(String type, String id, String name) {
        DeviceFactory vendorA = new VendorAFactory();
        DeviceFactory vendorB = new VendorBFactory();

        return switch (type) {
            case "Smart plug" -> new SmartPlug(id, name);
            case "Thermostat" -> new Thermostat(id, name);
            case "Temperature sensor" -> new TemperatureSensor(id, name);
            case "Vendor A light" -> new StatefulDevice(vendorA.createLight(id, name));
            case "Vendor B light" -> new StatefulDevice(vendorB.createLight(id, name));
            case "Vendor A plug" -> vendorA.createPlug(id, name);
            case "Vendor B plug" -> vendorB.createPlug(id, name);
            default -> new DimmableLight(id, name);
        };
    }

    private void addGroup() {
        DeviceGroup group = selectedGroup();
        if (group == null) {
            info("Select a floor or room first.");
            return;
        }
        TextInputDialog nameDialog = new TextInputDialog("New Room");
        nameDialog.setTitle("Add room/group");
        nameDialog.setHeaderText("Add inside " + group.getName());
        nameDialog.setContentText("Name:");
        Optional<String> name = nameDialog.showAndWait();
        if (name.isEmpty() || name.get().isBlank()) return;

        group.add(new DeviceGroup("G" + (counter++), name.get().trim()));
        reload();
    }

    private void removeSelected() {
        TreeItem<Device> sel = tree.getSelectionModel().getSelectedItem();
        if (sel == null || sel.getParent() == null) {
            info("Select an item to remove. The top level cannot be removed.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Remove " + sel.getValue().getName() + "?", ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.OK) return;

        if (sel.getParent().getValue() instanceof DeviceGroup parent) {
            parent.remove(sel.getValue());
            reload();
        }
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