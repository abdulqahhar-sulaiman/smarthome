
package com.smarthome.energy;

import com.smarthome.device.Configurable;
import com.smarthome.device.Device;
import com.smarthome.simulated.SmartPlug;

import java.util.List;

public class EcoPolicy implements EnergyPolicy {

    @Override
    public String getName() {
        return "Eco Policy";
    }

    @Override
    public void apply(List<Device> devices) {

        for (Device device : devices) {

            if (device instanceof SmartPlug plug) {
                plug.setSetting("loadWatts", 30);
                plug.turnOn();
            }

            else if (device instanceof Configurable configurable
                    && device.getName().toLowerCase().contains("light")) {
                configurable.setSetting("brightness", 40);
                device.turnOn();
            }

            else if (device instanceof Configurable configurable
                    && device.getName().toLowerCase().contains("thermostat")) {
                configurable.setSetting("targetTemp", 26);
                device.turnOn();
            }
        }
    }
}

