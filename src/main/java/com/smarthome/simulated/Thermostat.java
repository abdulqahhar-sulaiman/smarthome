package com.smarthome.simulated;

import com.smarthome.device.Configurable;
import com.smarthome.device.Device;

import java.util.LinkedHashMap;
import java.util.Map;

public class Thermostat implements Device, Configurable {
    private final String id;
    private final String name;
    private boolean on = false;
    private int targetTemp = 22;

    public Thermostat(String id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public void turnOn()    { on = true; }
    @Override public void turnOff()   { on = false; }
    @Override public boolean isOn()   { return on; }

    @Override
    public void setSetting(String key, int value) {
        if (!key.equals("targetTemp")) {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }
        if (value < 16 || value > 30) {
            throw new IllegalArgumentException("Target temperature must be 16 to 30");
        }
        targetTemp = value;
    }

    @Override
    public int getSetting(String key) {
        if (!key.equals("targetTemp")) {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }
        return targetTemp;
    }

    @Override
    public Map<String, Integer> getAllSettings() {
        Map<String, Integer> all = new LinkedHashMap<>();
        all.put("targetTemp", targetTemp);
        return all;
    }

    @Override
    public String getStatus() {
        return name + ": " + (on ? "ON" : "OFF") + ", target " + targetTemp + " C";
    }
}