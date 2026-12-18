package com.smarthome.adapter;

import com.smarthome.device.Device;
import com.smarthome.vendor.VendorALight;
import com.smarthome.vendor.VendorBLight;

import java.util.List;

public class AdapterDemo {
    public static void main(String[] args) {
        List<Device> devices = List.of(
                new VendorALightAdapter("A1", "Living Room Light", new VendorALight()),
                new VendorBLightAdapter("B1", "Bedroom Light", new VendorBLight())
        );

        for (Device d : devices) {
            d.turnOn();
            System.out.println(d.getStatus());
        }
        for (Device d : devices) {
            d.turnOff();
            System.out.println(d.getStatus());
        }
    }
}