package com.smarthome.factory;

import com.smarthome.device.Device;

/** Creates a family of matching devices for one vendor. */
public interface DeviceFactory {
    String getVendorName();
    Device createLight(String id, String name);
    Device createPlug(String id, String name);
}