
package com.smarthome.ui;

import com.smarthome.alerts.Alert;
import com.smarthome.alerts.AlertChain;
import com.smarthome.alerts.AlertSeverity;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AlertsPage extends BorderPane {

    private final AlertChain alertChain = new AlertChain();

    private final javafx.collections.ObservableList<Alert> alerts =
            FXCollections.observableArrayList();

    private final Set<String> processedAlerts = new HashSet<>();

    private final ListView<Alert> alertList = new ListView<>(alerts);
    private final TextArea activityLog = new TextArea();

    private final TextField messageField = new TextField();
    private final ComboBox<AlertSeverity> severityBox =
            new ComboBox<>();

    private final Label statusLabel = new Label(
            "Create an alert to get started."
    );

    public AlertsPage() {
        setPadding(new Insets(20));

        Label heading = new Label("Alerts Center");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label description = new Label(
                "Create, acknowledge and process household alerts."
        );

        VBox header = new VBox(6, heading, description);

        messageField.setPromptText("Enter alert message");

        severityBox.setItems(
                FXCollections.observableArrayList(AlertSeverity.values())
        );
        severityBox.setValue(AlertSeverity.INFO);

        Button createButton = new Button("Create Alert");
        createButton.setOnAction(e -> createAlert());

        Button acknowledgeButton = new Button("Acknowledge Selected");
        acknowledgeButton.setOnAction(e -> acknowledgeSelected());

        Button processButton = new Button("Process Selected");
        processButton.setOnAction(e -> processSelected());

        HBox form = new HBox(10,
                new Label("Message:"),
                messageField,
                new Label("Severity:"),
                severityBox,
                createButton
        );
        HBox.setHgrow(messageField, Priority.ALWAYS);

        alertList.setPlaceholder(
                new Label("No alerts have been created.")
        );

        alertList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Alert alert, boolean empty) {
                super.updateItem(alert, empty);

                if (empty || alert == null) {
                    setText(null);
                } else {
                    String acknowledged = alert.isAcknowledged()
                            ? "Acknowledged"
                            : "Not acknowledged";

                    String processed = processedAlerts.contains(alert.getId())
                            ? " | Processed"
                            : "";

                    setText(
                            alert.getSeverity() + " | "
                                    + alert.getMessage() + " | "
                                    + acknowledged + processed
                    );
                }
            }
        });

        VBox listSection = new VBox(10,
                new Label("Household Alerts"),
                alertList,
                new HBox(10, acknowledgeButton, processButton),
                statusLabel
        );
        VBox.setVgrow(alertList, Priority.ALWAYS);

        activityLog.setEditable(false);
        activityLog.setWrapText(true);
        activityLog.setPrefRowCount(8);

        VBox logSection = new VBox(8,
                new Label("Alert Activity"),
                activityLog
        );

        VBox main = new VBox(18, header, form, listSection, logSection);
        VBox.setVgrow(listSection, Priority.ALWAYS);

        setCenter(main);
    }

    private void createAlert() {
        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            statusLabel.setText("Please enter an alert message.");
            return;
        }

        Alert alert = new Alert(
                UUID.randomUUID().toString(),
                message,
                severityBox.getValue(),
                "Household owner"
        );

        alerts.add(alert);
        alertList.getSelectionModel().select(alert);

        activityLog.appendText(
                "Created " + alert.getSeverity()
                        + " alert: " + alert.getMessage() + "\n"
        );

        messageField.clear();
        statusLabel.setText("Alert created. You can acknowledge or process it.");
    }

    private void acknowledgeSelected() {
        Alert alert = alertList.getSelectionModel().getSelectedItem();

        if (alert == null) {
            statusLabel.setText("Select an alert first.");
            return;
        }

        if (processedAlerts.contains(alert.getId())) {
            statusLabel.setText("This alert has already been processed.");
            return;
        }

        alert.acknowledge();
        alertList.refresh();

        activityLog.appendText(
                "Acknowledged alert: " + alert.getMessage() + "\n"
        );

        statusLabel.setText("Alert acknowledged.");
    }

    private void processSelected() {
        Alert alert = alertList.getSelectionModel().getSelectedItem();

        if (alert == null) {
            statusLabel.setText("Select an alert first.");
            return;
        }

        if (!processedAlerts.add(alert.getId())) {
            statusLabel.setText("This alert has already been processed.");
            return;
        }

        alertChain.processAlert(alert);

        activityLog.appendText(
                "Processed alert: " + alert.getMessage()
                        + "\nFinal severity: " + alert.getSeverity()
                        + "\nAcknowledged: " + alert.isAcknowledged()
                        + "\n-----------------------------\n"
        );

        alertList.refresh();

        statusLabel.setText(
                "Processing complete. Final severity: "
                        + alert.getSeverity()
        );
    }
}
