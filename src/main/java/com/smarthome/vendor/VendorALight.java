package com.smarthome.vendor;

public class VendorALight {
    private boolean lit = false;

    public void switchOn()  { lit = true; }
    public void switchOff() { lit = false; }
    public boolean isLit()  { return lit; }
}