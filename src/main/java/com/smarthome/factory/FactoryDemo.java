package com.smarthome.factory;

import com.smarthome.device.Device;
import com.smarthome.group.DeviceGroup;
import java.util.List;

public class FactoryDemo {
    public static void main(String[] args) {
        List<DeviceFactory> vendors = List.of(new VendorAFactory(), new VendorBFactory());
        DeviceGroup livingRoom = new DeviceGroup("room-1", "Living Room");

        int n = 1;
        for (DeviceFactory vendor : vendors) {
            Device light = vendor.createLight("light-" + n, vendor.getVendorName() + " Light");
            Device plug  = vendor.createPlug("plug-" + n, vendor.getVendorName() + " Plug");
            livingRoom.add(light);
            livingRoom.add(plug);
            n++;
        }

        livingRoom.turnOn();
        System.out.println(livingRoom.getStatus());
    }
}