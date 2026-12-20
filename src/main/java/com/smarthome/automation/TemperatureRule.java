package com.smarthome.automation;

import com.smarthome.command.Command;
import com.smarthome.simulated.TemperatureSensor;

public class TemperatureRule {

    private final double threshold;
    private final Command command;
    private final ExecutionHistory history;

    private boolean triggered = false;
    private boolean enabled = true;

    public TemperatureRule(
            TemperatureSensor sensor,
            double threshold,
            Command command) {

        this(sensor, threshold, command, null);
    }

    public TemperatureRule(
            TemperatureSensor sensor,
            double threshold,
            Command command,
            ExecutionHistory history) {

        this.threshold = threshold;
        this.command = command;
        this.history = history;

        sensor.addReadingListener(this::checkTemperature);
    }

    private void checkTemperature(double temperature) {

        if (!enabled) {
            return;
        }

        if (temperature > threshold && !triggered) {
            command.execute();
            triggered = true;

            if (history != null) {
                history.recordEvent(
                        "Temperature rule triggered at " + temperature + " C"
                );
            }
        }

        if (temperature <= threshold) {
            triggered = false;
        }
    }

    public void enable() {
        enabled = true;

        if (history != null) {
            history.recordEvent("Temperature rule enabled");
        }
    }

    public void disable() {
        enabled = false;

        if (history != null) {
            history.recordEvent("Temperature rule disabled");
        }
    }

    public boolean isEnabled() {
        return enabled;
    }
}