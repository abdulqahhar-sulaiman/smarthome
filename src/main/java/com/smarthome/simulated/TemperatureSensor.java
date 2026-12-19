
package com.smarthome.simulated;

import com.smarthome.device.Device;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class TemperatureSensor implements Device {
    private final String id;
    private final String name;
    private boolean on = true;
    private double reading = 21.0;

    // Components that want to receive temperature updates
    private final List<Consumer<Double>> listeners = new ArrayList<>();

    public TemperatureSensor(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public double getReading() {
        return reading;
    }

    public void setReading(double reading) {
        if (Double.compare(this.reading, reading) == 0) {
            return;
        }

        this.reading = reading;

        // Notify everyone subscribed to this sensor
        for (Consumer<Double> listener : listeners) {
            listener.accept(reading);
        }
    }

    public void addReadingListener(Consumer<Double> listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeReadingListener(Consumer<Double> listener) {
        listeners.remove(listener);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void turnOn() {
        on = true;
    }

    @Override
    public void turnOff() {
        on = false;
    }

    @Override
    public boolean isOn() {
        return on;
    }

    @Override
    public String getStatus() {
        return name + ": " +
                (on ? String.format(Locale.ROOT, "%.1f C", reading) : "OFF");
    }
}
