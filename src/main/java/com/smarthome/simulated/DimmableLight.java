package com.smarthome.simulated;

import com.smarthome.device.Configurable;
import com.smarthome.device.Device;

import java.util.LinkedHashMap;
import java.util.Map;

public class DimmableLight implements Device, Configurable {
    private final String id;
    private final String name;
    private boolean on = false;
    private int brightness = 100;

    public DimmableLight(String id, String name) {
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
        if (!key.equals("brightness")) {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }
        if (value < 0 || value > 100) {
            throw new IllegalArgumentException("Brightness must be 0 to 100");
        }
        brightness = value;
    }

    @Override
    public int getSetting(String key) {
        if (!key.equals("brightness")) {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }
        return brightness;
    }

    @Override
    public Map<String, Integer> getAllSettings() {
        Map<String, Integer> all = new LinkedHashMap<>();
        all.put("brightness", brightness);
        return all;
    }

    @Override
    public String getStatus() {
        return name + ": " + (on ? "ON" : "OFF") + ", brightness " + brightness + "%";
    }
}