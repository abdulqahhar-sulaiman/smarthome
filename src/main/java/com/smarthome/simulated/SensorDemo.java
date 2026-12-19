package com.smarthome.simulated;

public class SensorDemo {
    public static void main(String[] args) {
        SmartPlug plug = new SmartPlug("P1", "Heater Plug");
        TemperatureSensor sensor = new TemperatureSensor("S1", "Hall Sensor");
        sensor.addReadingListener(newTemperature ->
                System.out.println("Observer notified: "
                        + newTemperature + " C")
        );

        System.out.println(plug.getStatus());
        plug.turnOn();
        System.out.println(plug.getStatus());
        plug.setSetting("loadWatts", 1500);
        System.out.println(plug.getStatus());

        System.out.println(sensor.getStatus());
        sensor.setReading(28.5);
        sensor.setReading(30.0);

        java.util.function.Consumer<Double> testListener =
                value -> System.out.println("Test listener: " + value);

        sensor.addReadingListener(testListener);
        sensor.setReading(31.0);

        sensor.removeReadingListener(testListener);
        sensor.setReading(32.0);
        System.out.println(sensor.getStatus());
        sensor.turnOff();
        System.out.println(sensor.getStatus());
    }
}