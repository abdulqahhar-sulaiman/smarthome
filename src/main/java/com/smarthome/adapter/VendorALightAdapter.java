package com.smarthome.adapter;

import com.smarthome.device.Device;
import com.smarthome.vendor.VendorALight;

public class VendorALightAdapter implements Device {
    private final String id;
    private final String name;
    private final VendorALight light;

    public VendorALightAdapter(String id, String name, VendorALight light) {
        this.id = id;
        this.name = name;
        this.light = light;
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public void turnOn()    { light.switchOn(); }
    @Override public void turnOff()   { light.switchOff(); }
    @Override public boolean isOn()   { return light.isLit(); }
    @Override public String getStatus() { return name + " (Vendor A): " + (isOn() ? "ON" : "OFF"); }
}