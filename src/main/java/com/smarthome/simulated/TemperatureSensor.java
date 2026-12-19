package com.smarthome.simulated;

import com.smarthome.device.Device;

import java.util.Locale;

public class TemperatureSensor implements Device {
    private final String id;
    private final String name;
    private boolean on = true;
    private double reading = 21.0;

    public TemperatureSensor(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public double getReading()            { return reading; }
    public void setReading(double reading) { this.reading = reading; }

    @Override public String getId()   { return id; }
    @Override public String getName() { return name; }
    @Override public void turnOn()    { on = true; }
    @Override public void turnOff()   { on = false; }
    @Override public boolean isOn()   { return on; }

    @Override
    public String getStatus() {
        return name + ": " + (on ? String.format(Locale.ROOT, "%.1f C", reading) : "OFF");
    }
}