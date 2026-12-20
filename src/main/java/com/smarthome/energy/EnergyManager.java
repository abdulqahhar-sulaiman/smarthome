
package com.smarthome.energy;

import com.smarthome.device.Device;
import java.util.List;

public class EnergyManager {

    private final List<Device> devices;
    private EnergyPolicy currentPolicy;

    public EnergyManager(List<Device> devices) {
        this.devices = devices;
    }

    public void setPolicy(EnergyPolicy policy) {
        if (policy == null) {
            throw new IllegalArgumentException(
                    "Energy policy cannot be null."
            );
        }

        this.currentPolicy = policy;
    }

    public void applyPolicy() {
        if (currentPolicy == null) {
            throw new IllegalStateException(
                    "Please select an energy policy first."
            );
        }

        currentPolicy.apply(devices);

        System.out.println(
                "Applied energy policy: " + currentPolicy.getName()
        );
    }

    public String getCurrentPolicyName() {
        if (currentPolicy == null) {
            return "No policy selected";
        }

        return currentPolicy.getName();
    }
}
