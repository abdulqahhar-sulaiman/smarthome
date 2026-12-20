
package com.smarthome.energy;

import com.smarthome.device.Device;
import java.util.List;

public class AwayPolicy implements EnergyPolicy {

    @Override
    public String getName() {
        return "Away Policy";
    }

    @Override
    public void apply(List<Device> devices) {

        for (Device device : devices) {
            device.turnOff();
        }
    }
}
