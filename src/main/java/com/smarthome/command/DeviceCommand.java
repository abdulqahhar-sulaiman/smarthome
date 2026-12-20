package com.smarthome.command;

import com.smarthome.device.Device;

public class DeviceCommand implements Command {

    private final Device device;
    private final boolean turnOn;

    public DeviceCommand(Device device, boolean turnOn) {
        this.device = device;
        this.turnOn = turnOn;
    }

    @Override
    public void execute() {
        if (turnOn) {
            device.turnOn();
        } else {
            device.turnOff();
        }
    }

    @Override
    public void undo() {
        if (turnOn) {
            device.turnOff();
        } else {
            device.turnOn();
        }
    }
}