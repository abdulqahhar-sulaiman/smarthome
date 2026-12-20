package com.smarthome.monitoring;

import com.smarthome.simulated.TemperatureSensor;

import java.util.function.Consumer;

public class TemperatureMonitor {

    private final TemperatureSensor sensor;
    private final Consumer<Double> listener;

    public TemperatureMonitor(TemperatureSensor sensor) {
        this.sensor = sensor;

        this.listener = temperature ->
                System.out.println(
                        "Live Temperature: " + temperature + " °C"
                );
    }

    public void start() {
        sensor.addReadingListener(listener);
        System.out.println("Temperature monitoring started.");
    }

    public void stop() {
        sensor.removeReadingListener(listener);
        System.out.println("Temperature monitoring stopped.");
    }
}