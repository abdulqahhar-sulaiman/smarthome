package com.smarthome.simulated;

import com.smarthome.device.Configurable;
import com.smarthome.device.Device;

import java.util.List;

public class SettingsDemo {
    public static void main(String[] args) {
        List<Device> devices = List.of(
                new DimmableLight("D1", "Reading Lamp"),
                new Thermostat("T1", "Hall Thermostat")
        );

        for (Device d : devices) {
            d.turnOn();
            if (d instanceof Configurable c) {
                String key = c.getAllSettings().keySet().iterator().next();
                System.out.println("Settings before: " + c.getAllSettings());
                c.setSetting(key, key.equals("brightness") ? 40 : 25);
                System.out.println("Settings after:  " + c.getAllSettings());
            }
            System.out.println(d.getStatus());
        }

        DimmableLight lamp = (DimmableLight) devices.get(0);
        try {
            lamp.setSetting("brightness", 150);
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}