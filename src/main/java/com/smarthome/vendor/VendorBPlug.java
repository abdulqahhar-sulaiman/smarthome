package com.smarthome.vendor;

/** Simulated Vendor B smart plug: mode-based API (ACTIVE / STANDBY). */
public class VendorBPlug {
    private String mode = "STANDBY";

    public void setMode(String mode) { this.mode = mode; }
    public String getMode()          { return mode; }
}