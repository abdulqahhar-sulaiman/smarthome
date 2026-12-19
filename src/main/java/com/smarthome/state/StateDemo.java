package com.smarthome.state;

import com.smarthome.adapter.VendorALightAdapter;
import com.smarthome.vendor.VendorALight;

public class StateDemo {
    public static void main(String[] args) {
        StatefulDevice lamp = new StatefulDevice(
                new VendorALightAdapter("A1", "Hall Light", new VendorALight()));

        lamp.turnOn();
        System.out.println(lamp.getStatus());

        lamp.disconnect();
        lamp.turnOff();
        System.out.println(lamp.getStatus());

        lamp.connect();
        lamp.turnOff();
        System.out.println(lamp.getStatus());

        lamp.reportFault();
        lamp.turnOn();
        System.out.println(lamp.getStatus());

        lamp.repair();
        lamp.turnOn();
        System.out.println(lamp.getStatus());
    }
}