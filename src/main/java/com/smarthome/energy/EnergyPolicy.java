
package com.smarthome.energy;

import com.smarthome.device.Device;
import java.util.List;

public interface EnergyPolicy {

    String getName();

    void apply(List<Device> devices);
}


