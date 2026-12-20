
package com.smarthome.energy;

import com.smarthome.device.Device;
import com.smarthome.simulated.SmartPlug;
import com.smarthome.simulated.DimmableLight;
import com.smarthome.simulated.Thermostat;

import java.util.List;

public class EnergyReportTest {

    public static void main(String[] args) {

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

        EnergyManager manager = new EnergyManager(devices);

        EnergyConsumptionSimulator simulator =
                new EnergyConsumptionSimulator();

        // COMFORT POLICY
        manager.setPolicy(new ComfortPolicy());
        manager.applyPolicy();

        double comfortConsumption =
                simulator.calculateDailyConsumption(devices);

        // ECO POLICY
        manager.setPolicy(new EcoPolicy());
        manager.applyPolicy();

        double ecoConsumption =
                simulator.calculateDailyConsumption(devices);

        // AWAY POLICY
        manager.setPolicy(new AwayPolicy());
        manager.applyPolicy();

        double awayConsumption =
                simulator.calculateDailyConsumption(devices);

        // Calculate savings
        double energySaved = comfortConsumption - ecoConsumption;

        double savingsPercentage =
                (energySaved / comfortConsumption) * 100;

        // Display report
        System.out.println("\n==================================");
        System.out.println(" SMART HOME ENERGY REPORT");
        System.out.println("==================================");

        System.out.printf(
                "Comfort daily consumption: %.3f kWh%n",
                comfortConsumption
        );

        System.out.printf(
                "Eco daily consumption:     %.3f kWh%n",
                ecoConsumption
        );

        System.out.printf(
                "Away daily consumption:    %.3f kWh%n",
                awayConsumption
        );

        System.out.println("----------------------------------");

        System.out.printf(
                "Energy saved using Eco:    %.3f kWh%n",
                energySaved
        );

        System.out.printf(
                "Eco savings percentage:    %.2f%%%n",
                savingsPercentage
        );

        System.out.println("==================================");
    }
}

