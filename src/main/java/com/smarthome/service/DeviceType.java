package com.smarthome.service;

public enum DeviceType {
    DIMMABLE_LIGHT("Dimmable light"),
    SMART_PLUG("Smart plug"),
    THERMOSTAT("Thermostat"),
    TEMPERATURE_SENSOR("Temperature sensor"),
    VENDOR_A_LIGHT("Vendor A light"),
    VENDOR_B_LIGHT("Vendor B light"),
    VENDOR_A_PLUG("Vendor A plug"),
    VENDOR_B_PLUG("Vendor B plug");

    private final String label;

    DeviceType(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override public String toString() { return label; }
}