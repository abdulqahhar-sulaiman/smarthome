package com.smarthome.device;
    public interface Device {
        String getId();
        String getName();
        void turnOn();
        void turnOff();
        boolean isOn();
        String getStatus();
    }
