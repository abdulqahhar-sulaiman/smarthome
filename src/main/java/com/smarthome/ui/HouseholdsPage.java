package com.smarthome.ui;

import com.smarthome.device.Device;
import com.smarthome.group.DeviceGroup;
import com.smarthome.security.Household;
import com.smarthome.security.Role;
import com.smarthome.security.User;
import com.smarthome.service.SmartHomeFacade;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import java.util.ArrayList;
import java.util.List;

public class HouseholdsPage extends VBox {
    private final SmartHomeFacade facade;
    private final Household home;
    private final TableView<User> membersTable = new TableView<>();
    private final Label message = new Label();

    public HouseholdsPage(SmartHomeFacade facade) {
        this.facade = facade;
        this.home = facade.getDefaultHousehold();
        setSpacing(12);
        setPadding(new Insets(8));

        User me = facade.getCurrentUser();
        Role myRole = home.getRole(me).orElse(Role.GUEST);

        Label title = new Label(home.getName());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        buildMembersTable();
        getChildren().addAll(title, new Label("Your role: " + myRole),
                new Label("Members"), membersTable);

        if (myRole == Role.OWNER) {
            getChildren().addAll(buildAddMemberForm(), buildGuestAccessForm());
        } else {
            getChildren().add(new Label("Only the owner can add members or change guest access."));
        }
        getChildren().add(message);
    }

    private void buildMembersTable() {
        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisplayName()));
        TableColumn<User, String> userCol = new TableColumn<>("Username");
        userCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(
                home.getRole(c.getValue()).map(Enum::name).orElse("")));
        membersTable.getColumns().addAll(nameCol, userCol, roleCol);
        membersTable.setPrefHeight(180);
        refreshMembers();
    }

    private void refreshMembers() {
        membersTable.getItems().setAll(home.getMembers());
    }

    private HBox buildAddMemberForm() {
        TextField username = new TextField();
        username.setPromptText("Username to add");
        ChoiceBox<Role> role = new ChoiceBox<>(
                FXCollections.observableArrayList(Role.MEMBER, Role.GUEST));
        role.setValue(Role.GUEST);
        Button add = new Button("Add member");
        add.setOnAction(e -> {
            try {
                facade.addMember(home, username.getText(), role.getValue());
                username.clear();
                refreshMembers();
                showInfo("Member added.");
            } catch (RuntimeException ex) {
                showError(ex.getMessage());
            }
        });
        HBox row = new HBox(8, new Label("Add member:"), username, role, add);
        row.setPadding(new Insets(8, 0, 0, 0));
        return row;
    }

    private VBox buildGuestAccessForm() {
        ChoiceBox<User> guest = new ChoiceBox<>();
        guest.setConverter(new StringConverter<>() {
            @Override public String toString(User u) {
                return u == null ? "" : u.getDisplayName() + " (" + u.getUsername() + ")";
            }
            @Override public User fromString(String s) { return null; }
        });
        ChoiceBox<Device> target = new ChoiceBox<>();
        target.setConverter(new StringConverter<>() {
            @Override public String toString(Device d) { return d == null ? "" : d.getName(); }
            @Override public Device fromString(String s) { return null; }
        });

        Button reload = new Button("Refresh lists");
        reload.setOnAction(e -> loadChoices(guest, target));
        loadChoices(guest, target);

        Button grant = new Button("Grant access");
        Button revoke = new Button("Revoke access");
        grant.setOnAction(e -> changeAccess(guest, target, true));
        revoke.setOnAction(e -> changeAccess(guest, target, false));

        HBox row = new HBox(8, guest, target, grant, revoke, reload);
        Label hint = new Label("Guest access: pick a guest and a room or device. "
                + "Use Refresh lists after adding devices on the Devices page.");
        hint.setWrapText(true);
        VBox box = new VBox(8, new Separator(), new Label("Guest access"), hint, row);
        return box;
    }

    private void loadChoices(ChoiceBox<User> guest, ChoiceBox<Device> target) {
        guest.getItems().setAll(home.getMembers().stream()
                .filter(u -> home.getRole(u).orElse(null) == Role.GUEST)
                .toList());
        List<Device> all = new ArrayList<>();
        for (Device d : home.getRoot().getChildren()) {
            collect(d, all);
        }
        target.getItems().setAll(all);
    }

    private void collect(Device d, List<Device> out) {
        out.add(d);
        if (d instanceof DeviceGroup g) {
            for (Device child : g.getChildren()) {
                collect(child, out);
            }
        }
    }

    private void changeAccess(ChoiceBox<User> guest, ChoiceBox<Device> target, boolean grant) {
        if (guest.getValue() == null || target.getValue() == null) {
            showError("Pick a guest and a room or device first.");
            return;
        }
        try {
            if (grant) {
                facade.grantGuestAccess(home, guest.getValue().getUsername(), target.getValue());
                showInfo(guest.getValue().getDisplayName() + " can now control " + target.getValue().getName());
            } else {
                facade.revokeGuestAccess(home, guest.getValue().getUsername(), target.getValue());
                showInfo("Access to " + target.getValue().getName() + " revoked.");
            }
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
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