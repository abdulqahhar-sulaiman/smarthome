package com.smarthome.vendor;

/** Simulated Vendor A smart plug: power up/down API. */
public class VendorAPlug {
    private final String serial;
    private boolean powered;

    public VendorAPlug(String serial) { this.serial = serial; }

    public void powerUp()      { powered = true; }
    public void powerDown()    { powered = false; }
    public boolean isPowered() { return powered; }
    public String getSerial()  { return serial; }
}