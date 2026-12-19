package com.smarthome.simulated;

public class SensorDemo {
    public static void main(String[] args) {
        SmartPlug plug = new SmartPlug("P1", "Heater Plug");
        TemperatureSensor sensor = new TemperatureSensor("S1", "Hall Sensor");

        System.out.println(plug.getStatus());
        plug.turnOn();
        System.out.println(plug.getStatus());
        plug.setSetting("loadWatts", 1500);
        System.out.println(plug.getStatus());

        System.out.println(sensor.getStatus());
        sensor.setReading(28.5);
        System.out.println(sensor.getStatus());
        sensor.turnOff();
        System.out.println(sensor.getStatus());
    }
}