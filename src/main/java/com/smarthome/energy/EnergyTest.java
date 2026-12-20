

package com.smarthome.energy;

import com.smarthome.device.Device;
import com.smarthome.simulated.SmartPlug;
import com.smarthome.simulated.DimmableLight;
import com.smarthome.simulated.Thermostat;

import java.util.List;

public class EnergyTest {

    public static void main(String[] args) {

        // Create simulated smart-home devices
        SmartPlug plug = new SmartPlug(
                "P1", "Living Room Plug"
        );

        DimmableLight light = new DimmableLight(
                "L1", "Living Room Light"
        );

        Thermostat thermostat = new Thermostat(
                "T1", "Living Room Thermostat"
        );

        List<Device> devices = List.of(
                plug, light, thermostat
        );

        // Create the Energy Manager
        EnergyManager manager = new EnergyManager(devices);

        // TEST 1: COMFORT POLICY
        System.out.println("\n===== COMFORT POLICY =====");

        manager.setPolicy(new ComfortPolicy());
        manager.applyPolicy();

        displayDevices(devices, plug, light, thermostat);

        // TEST 2: ECO POLICY
        System.out.println("\n===== ECO POLICY =====");

        manager.setPolicy(new EcoPolicy());
        manager.applyPolicy();

        displayDevices(devices, plug, light, thermostat);

        // TEST 3: AWAY POLICY
        System.out.println("\n===== AWAY POLICY =====");

        manager.setPolicy(new AwayPolicy());
        manager.applyPolicy();

        displayDevices(devices, plug, light, thermostat);
    }

    private static void displayDevices(
            List<Device> devices,
            SmartPlug plug,
            DimmableLight light,
            Thermostat thermostat) {

        for (Device device : devices) {
            System.out.println(device.getStatus());
        }

        System.out.println(
                "Smart plug current consumption: "
                        + plug.getCurrentWatts() + " W"
        );

        System.out.println(
                "Light brightness: "
                        + light.getSetting("brightness") + "%"
        );

        System.out.println(
                "Thermostat target: "
                        + thermostat.getSetting("targetTemp") + " C"
        );
    }
}

