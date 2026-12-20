package com.smarthome.security;

import com.smarthome.device.Device;
import com.smarthome.factory.DeviceFactory;
import com.smarthome.factory.VendorAFactory;
import com.smarthome.group.DeviceGroup;

public class HouseholdDemo {
    public static void main(String[] args) {
        User owner = new User("u1", "abdul", "Abdul");
        User guest = new User("u2", "guest1", "Guest One");

        Household home = new Household("h1", "Home", owner);
        home.addMember(owner, guest, Role.GUEST);

        DeviceFactory vendor = new VendorAFactory();
        Device hallLight = vendor.createLight("light-1", "Hall Light");
        Device heater = vendor.createPlug("plug-1", "Heater Plug");
        Device lamp = vendor.createLight("light-2", "Guest Room Lamp");

        DeviceGroup guestRoom = new DeviceGroup("room-2", "Guest Room");
        guestRoom.add(lamp);

        for (Device d : new Device[]{hallLight, heater, guestRoom}) {
            home.registerDevice(owner, d);
        }

        home.grantGuestAccess(owner, guest, guestRoom);

        System.out.println("Owner controls heater: " + home.canControl(owner, heater));
        System.out.println("Guest controls heater: " + home.canControl(guest, heater));
        System.out.println("Guest controls hall light: " + home.canControl(guest, hallLight));
        System.out.println("Guest controls guest room: " + home.canControl(guest, guestRoom));
        System.out.println("Guest controls guest room lamp: " + home.canControl(guest, lamp));

        try {
            home.addMember(guest, new User("u3", "x", "Intruder"), Role.MEMBER);
        } catch (SecurityException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
    }
}