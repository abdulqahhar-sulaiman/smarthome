package com.smarthome.simulated;

import com.smarthome.device.Configurable;
import com.smarthome.device.Device;

import java.util.LinkedHashMap;
import java.util.Map;

public class SmartPlug implements Device, Configurable {
    private final String id;
    private final String name;
    private boolean on = false;
    private int loadWatts = 60;

    public SmartPlug(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getCurrentWatts() { return on ? loadWatts : 0; }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public void turnOn()    { on = true; }
    @Override public void turnOff()   { on = false; }
    @Override public boolean isOn()   { return on; }

    @Override
    public void setSetting(String key, int value) {
        if (!key.equals("loadWatts")) {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }
        if (value < 0 || value > 2000) {
            throw new IllegalArgumentException("Load must be 0 to 2000 watts");
        }
        loadWatts = value;
    }

    @Override
    public int getSetting(String key) {
        if (!key.equals("loadWatts")) {
            throw new IllegalArgumentException("Unknown setting: " + key);
        }
        return loadWatts;
    }

    @Override
    public Map<String, Integer> getAllSettings() {
        Map<String, Integer> all = new LinkedHashMap<>();
        all.put("loadWatts", loadWatts);
        return all;
    }

    @Override
    public String getStatus() {
        return name + ": " + (on ? "ON" : "OFF") + ", drawing " + getCurrentWatts() + " W";
    }
}