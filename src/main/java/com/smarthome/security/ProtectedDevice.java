package com.smarthome.security;

import com.smarthome.device.Device;

/** Wraps a Device and checks the acting user's permissions before any control action. */
public class ProtectedDevice implements Device {
    private final Device target;
    private final Household household;
    private final User user;

    public ProtectedDevice(Device target, Household household, User user) {
        this.target = target;
        this.household = household;
        this.user = user;
    }

    @Override public String getId()     { return target.getId(); }
    @Override public String getName()   { return target.getName(); }
    @Override public boolean isOn()     { return target.isOn(); }
    @Override public String getStatus() { return target.getStatus(); }

    @Override public void turnOn() {
        checkAccess("turn on");
        target.turnOn();
    }

    @Override public void turnOff() {
        checkAccess("turn off");
        target.turnOff();
    }

    private void checkAccess(String action) {
        if (!household.canControl(user, target)) {
            throw new SecurityException(
                    user.getDisplayName() + " is not allowed to " + action + " " + target.getName());
        }
    }
}