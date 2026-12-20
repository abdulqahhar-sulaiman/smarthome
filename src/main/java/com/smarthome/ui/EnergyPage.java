
package com.smarthome.ui;

import com.smarthome.device.Device;
import com.smarthome.energy.*;
import com.smarthome.group.DeviceGroup;
import com.smarthome.security.Household;
import com.smarthome.security.Role;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

public class EnergyPage extends BorderPane {

    private final List<Device> devices = new ArrayList<>();

    private final EnergyManager energyManager;
    private final EnergyConsumptionSimulator simulator =
            new EnergyConsumptionSimulator();

    private final ComboBox<String> policyBox = new ComboBox<>();

    private final Label currentPolicyLabel =
            new Label("Current policy: No policy selected");

    private final Label consumptionLabel =
            new Label("Daily consumption: Not calculated");

    private final Label deviceCountLabel = new Label();

    private final Label permissionLabel = new Label();

    private final boolean canControlDevices;

    public EnergyPage(Household household, Role role) {
        setPadding(new Insets(20));

        collectDevices(household.getRoot(), devices);

        energyManager = new EnergyManager(devices);

        canControlDevices = role.canControlAnyDevice();

        Label heading = new Label("Energy Management");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label description = new Label(
                "Manage energy-saving strategies and estimate daily consumption."
        );

        deviceCountLabel.setText(
                "Devices included in calculation: " + devices.size()
        );

        policyBox.getItems().addAll(
                "Comfort Policy",
                "Eco Policy",
                "Away Policy"
        );

        policyBox.setValue("Eco Policy");

        Button applyButton = new Button("Apply Selected Policy");
        applyButton.setOnAction(e -> applySelectedPolicy());

        Button calculateButton = new Button("Calculate Consumption");
        calculateButton.setOnAction(e -> calculateConsumption());

        applyButton.setDisable(!canControlDevices);

        permissionLabel.setText(
                canControlDevices
                        ? "You have permission to apply energy policies."
                        : "Guest access: you can view energy estimates, "
                        + "but cannot change device settings."
        );

        VBox policySection = new VBox(12,
                new Label("Select Energy Strategy"),
                policyBox,
                new HBox(10, applyButton, calculateButton),
                currentPolicyLabel,
                permissionLabel
        );

        policySection.setPadding(new Insets(15));
        policySection.setStyle(
                "-fx-background-color: #f4f6f7; -fx-background-radius: 8;"
        );

        VBox reportSection = new VBox(12,
                new Label("Energy Report"),
                deviceCountLabel,
                consumptionLabel
        );

        reportSection.setPadding(new Insets(15));
        reportSection.setStyle(
                "-fx-background-color: #eaf2f8; -fx-background-radius: 8;"
        );

        VBox main = new VBox(20,
                heading,
                description,
                policySection,
                reportSection
        );

        setCenter(main);

        calculateConsumption();
    }

    private void collectDevices(Device device, List<Device> result) {
        if (device instanceof DeviceGroup group) {
            for (Device child : group.getChildren()) {
                collectDevices(child, result);
            }
        } else {
            result.add(device);
        }
    }

    private void applySelectedPolicy() {
        if (!canControlDevices) {
            permissionLabel.setText(
                    "You do not have permission to change device settings."
            );
            return;
        }

        String selected = policyBox.getValue();

        if (selected == null) {
            permissionLabel.setText("Please select an energy policy.");
            return;
        }

        EnergyPolicy policy;

        switch (selected) {
            case "Comfort Policy":
                policy = new ComfortPolicy();
                break;

            case "Eco Policy":
                policy = new EcoPolicy();
                break;

            case "Away Policy":
                policy = new AwayPolicy();
                break;

            default:
                return;
        }

        energyManager.setPolicy(policy);
        energyManager.applyPolicy();

        currentPolicyLabel.setText(
                "Current policy: " + energyManager.getCurrentPolicyName()
        );

        permissionLabel.setText(
                "Policy applied successfully."
        );

        calculateConsumption();
    }

    private void calculateConsumption() {
        double consumption =
                simulator.calculateDailyConsumption(devices);

        consumptionLabel.setText(
                String.format(
                        "Estimated daily consumption: %.3f kWh",
                        consumption
                )
        );
    }
}


