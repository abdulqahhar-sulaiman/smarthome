package com.smarthome.adapter;

import com.smarthome.device.Device;
import com.smarthome.vendor.VendorAPlug;

public class VendorAPlugAdapter implements Device {
    private final String id;
    private final String name;
    private final VendorAPlug plug;

    public VendorAPlugAdapter(String id, String name, VendorAPlug plug) {
        this.id = id;
        this.name = name;
        this.plug = plug;
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public void turnOn()    { plug.powerUp(); }
    @Override public void turnOff()   { plug.powerDown(); }
    @Override public boolean isOn()   { return plug.isPowered(); }
    @Override public String getStatus() {
        return name + " (Vendor A plug): " + (isOn() ? "ON" : "OFF");
    }
}