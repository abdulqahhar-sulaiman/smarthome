package com.smarthome.ui;

import com.smarthome.adapter.VendorALightAdapter;
import com.smarthome.adapter.VendorBLightAdapter;
import com.smarthome.group.DeviceGroup;
import com.smarthome.simulated.DimmableLight;
import com.smarthome.simulated.Thermostat;
import com.smarthome.state.StatefulDevice;
import com.smarthome.vendor.VendorALight;
import com.smarthome.vendor.VendorBLight;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DevicePanelApp extends Application {
    @Override
    public void start(Stage stage) {
        DeviceGroup living = new DeviceGroup("R1", "Living Room");
        living.add(new DimmableLight("D1", "Reading Lamp"));
        living.add(new StatefulDevice(
                new VendorALightAdapter("A1", "Ceiling Light", new VendorALight())));

        DeviceGroup bedroom = new DeviceGroup("R2", "Bedroom");
        bedroom.add(new Thermostat("T1", "Bedroom Thermostat"));
        bedroom.add(new StatefulDevice(
                new VendorBLightAdapter("B1", "Bedside Light", new VendorBLight())));

        bedroom.add(new com.smarthome.simulated.SmartPlug("P1", "Heater Plug"));
        living.add(new com.smarthome.simulated.TemperatureSensor("S1", "Hall Sensor"));

        DeviceGroup floor = new DeviceGroup("F1", "Ground Floor");
        floor.add(living);
        floor.add(bedroom);

        stage.setTitle("Devices, Rooms & Groups");
        stage.setScene(new Scene(new DeviceDashboardPane(floor), 800, 500));
        stage.show();
    }
}