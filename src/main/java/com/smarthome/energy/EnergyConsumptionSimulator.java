
package com.smarthome.energy;

import com.smarthome.device.Device;
import com.smarthome.simulated.SmartPlug;
import com.smarthome.simulated.DimmableLight;
import com.smarthome.simulated.Thermostat;

import java.util.List;

public class EnergyConsumptionSimulator {

    private static final double PLUG_HOURS = 8;
    private static final double LIGHT_HOURS = 5;
    private static final double THERMOSTAT_HOURS = 6;

    private static final double LIGHT_MAX_WATTS = 12;

    public double calculateDailyConsumption(List<Device> devices) {

        double totalKwh = 0;

        for (Device device : devices) {

            if (device instanceof SmartPlug plug) {

                double kwh = plug.getCurrentWatts()
                        * PLUG_HOURS / 1000;

                totalKwh += kwh;
            }

            else if (device instanceof DimmableLight light) {

                double watts = light.isOn()
                        ? LIGHT_MAX_WATTS
                        * light.getSetting("brightness") / 100.0
                        : 0;

                double kwh = watts * LIGHT_HOURS / 1000;

                totalKwh += kwh;
            }

            else if (device instanceof Thermostat thermostat) {

                double watts = 0;

                if (thermostat.isOn()) {

                    int temperature =
                            thermostat.getSetting("targetTemp");

                    if (temperature == 22) {
                        watts = 800;
                    } else if (temperature == 26) {
                        watts = 600;
                    }
                }

                double kwh = watts * THERMOSTAT_HOURS / 1000;

                totalKwh += kwh;
            }
        }

        return totalKwh;
    }
}


