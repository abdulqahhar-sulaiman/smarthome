package com.smarthome.adapter;

import com.smarthome.device.Device;
import com.smarthome.vendor.VendorBPlug;

public class VendorBPlugAdapter implements Device {
    private final String id;
    private final String name;
    private final VendorBPlug plug;

    public VendorBPlugAdapter(String id, String name, VendorBPlug plug) {
        this.id = id;
        this.name = name;
        this.plug = plug;
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public void turnOn()    { plug.setMode("ACTIVE"); }
    @Override public void turnOff()   { plug.setMode("STANDBY"); }
    @Override public boolean isOn()   { return "ACTIVE".equals(plug.getMode()); }
    @Override public String getStatus() {
        return name + " (Vendor B plug): " + (isOn() ? "ON" : "OFF");
    }
}