package com.smarthome.vendor;

public class VendorBLight {
    private boolean powered = false;

    public void power(boolean on)  { powered = on; }
    public boolean getPowerState() { return powered; }
}