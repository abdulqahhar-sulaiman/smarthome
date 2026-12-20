package com.smarthome;

import com.smarthome.simulated.TemperatureSensor;
import com.smarthome.simulated.SmartPlug;
import com.smarthome.command.Command;
import com.smarthome.command.DeviceCommand;
import com.smarthome.command.Scene;
import com.smarthome.command.CommandHistory;
import com.smarthome.automation.TemperatureRule;
import com.smarthome.monitoring.TemperatureMonitor;
import com.smarthome.automation.ExecutionHistory;
import com.smarthome.automation.ScheduledRule;

public class MyFeaturesTest {

    public static void main(String[] args) {

        // Create devices
        SmartPlug plug = new SmartPlug("P1", "Heater Plug");
        TemperatureSensor sensor =
                new TemperatureSensor("S1", "Hall Sensor");

        // Test Command Pattern and Scene
        CommandHistory commandHistory = new CommandHistory();
        ExecutionHistory executionHistory = new ExecutionHistory();

        Scene goodNight = new Scene("Good Night");
        goodNight.addCommand(new DeviceCommand(plug, false));

        commandHistory.executeCommand(goodNight);
        executionHistory.recordEvent("Good Night scene executed");
        System.out.println("Good Night scene executed.");

        commandHistory.undoLastCommand();
        System.out.println("Scene undone.");

        // Test Live Temperature Monitoring
        TemperatureMonitor monitor =
                new TemperatureMonitor(sensor);

        monitor.start();

        // Test Temperature Automation Rule
        Command heaterOn = new DeviceCommand(plug, true);


        TemperatureRule rule =
                new TemperatureRule(sensor, 29.0, heaterOn, executionHistory);

        // Change temperature to trigger the rule
        // Test disabling the automation rule
        plug.turnOff();
        rule.disable();

        sensor.setReading(30.0);

        System.out.println("Rule enabled: " + rule.isEnabled());
        System.out.println("Heater after disabled rule: " + plug.getStatus());

// Test enabling the automation rule
        rule.enable();

        sensor.setReading(31.0);

        System.out.println("Rule enabled: " + rule.isEnabled());
        System.out.println("Heater after enabled rule: " + plug.getStatus());
        System.out.println("Heater status: " + plug.getStatus());
        monitor.stop();
        // Test scheduled automation
        ScheduledRule scheduledRule =
                new ScheduledRule(new DeviceCommand(plug, false), executionHistory);

        System.out.println("Starting scheduled rule...");
        scheduledRule.start(2);

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        scheduledRule.stop();
        System.out.println("Scheduled rule test completed.");
        executionHistory.showHistory();
        System.out.println("All feature tests completed.");
    }
}