package com.smarthome.adapter;

import com.smarthome.device.Device;
import com.smarthome.vendor.VendorBLight;

public class VendorBLightAdapter implements Device {
    private final String id;
    private final String name;
    private final VendorBLight light;

    public VendorBLightAdapter(String id, String name, VendorBLight light) {
        this.id = id;
        this.name = name;
        this.light = light;
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public void turnOn()    { light.power(true); }
    @Override public void turnOff()   { light.power(false); }
    @Override public boolean isOn()   { return light.getPowerState(); }
    @Override public String getStatus() { return name + " (Vendor B): " + (isOn() ? "ON" : "OFF"); }
}