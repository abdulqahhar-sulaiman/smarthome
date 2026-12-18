package com.smarthome.group;

import com.smarthome.adapter.VendorALightAdapter;
import com.smarthome.adapter.VendorBLightAdapter;
import com.smarthome.vendor.VendorALight;
import com.smarthome.vendor.VendorBLight;

public class CompositeDemo {
    public static void main(String[] args) {
        DeviceGroup livingRoom = new DeviceGroup("R1", "Living Room");
        livingRoom.add(new VendorALightAdapter("A1", "Ceiling Light", new VendorALight()));
        livingRoom.add(new VendorBLightAdapter("B1", "Lamp", new VendorBLight()));

        DeviceGroup bedroom = new DeviceGroup("R2", "Bedroom");
        bedroom.add(new VendorBLightAdapter("B2", "Bedside Light", new VendorBLight()));

        DeviceGroup groundFloor = new DeviceGroup("F1", "Ground Floor");
        groundFloor.add(livingRoom);
        groundFloor.add(bedroom);

        groundFloor.turnOn();
        System.out.println(groundFloor.getStatus());

        livingRoom.turnOff();
        System.out.println(groundFloor.getStatus());
    }
}